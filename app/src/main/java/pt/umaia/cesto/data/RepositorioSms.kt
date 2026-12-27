package pt.umaia.cesto.data

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.database.database
import com.google.firebase.database.getValue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withTimeoutOrNull
import pt.umaia.cesto.data.model.Alteracao
import pt.umaia.cesto.data.model.Chegada
import pt.umaia.cesto.data.model.Membro
import pt.umaia.cesto.data.model.ModoSms
import pt.umaia.cesto.data.model.NaFila
import pt.umaia.cesto.data.model.Produto
import pt.umaia.cesto.data.model.Sms

data class CanalSms(val chave: String, val numeros: List<String>)

object RepositorioSms {

    private fun lista(codigo: String) = Firebase.database.reference.child("listas").child(codigo)

    fun chave(codigo: String): Flow<String?> =
        ouvir(lista(codigo).child("chaveSms")) { it.getValue<String>() }.insistir()

    private fun membros(codigo: String): Flow<List<Membro>> = combine(
        RepositorioListas.nomes(codigo),
        ouvir(lista(codigo).child("contactos")) { dados ->
            dados.children.associate { it.key.orEmpty() to it.getValue<String>() }
        },
    ) { nomes, numeros -> nomes.map { (uid, nome) -> Membro(uid, nome, numeros[uid]) } }.insistir()

    fun canal(context: Context, codigo: String, uid: String): Flow<CanalSms?> = combine(
        chave(codigo), membros(codigo), Preferencias(context).modoSms,
    ) { chave, membros, modo ->
        val numeros = membros.filter { it.uid != uid }.mapNotNull { it.numero }
        if (chave != null && numeros.isNotEmpty() && modo == ModoSms.LIGADO && podeMandarSms(context)) {
            CanalSms(chave, numeros)
        } else {
            null
        }
    }.distinctUntilChanged()

    fun guardarNumero(codigo: String, uid: String, numero: String?) {
        lista(codigo).child("contactos").child(uid).setValue(numero)
    }

    suspend fun enviar(context: Context, codigo: String, dao: FilaDao) = coroutineScope {
        val uid = Sessao.garantir()
        val canal = canal(context, codigo, uid)
        enviarPorSms(
            porEnviar = combine(dao.porEnviarPorSms(codigo), canal) { linhas, pronto ->
                if (pronto == null) emptyList() else linhas.map { it.alteracao }.filter(::cabeNumSms)
            },
            semInternet = semInternet().stateIn(this, SharingStarted.Eagerly, false),
            enviar = { lote -> canal.first()?.let { mandar(context, codigo, uid, lote, it, dao) } ?: false },
            juntarMais = { delay(5_000) },
            esperar = { delay(30_000) },
        )
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun semInternet(): Flow<Boolean> = RepositorioFila.ligacao()
        .mapLatest { ligado ->
            if (!ligado) delay(10_000)
            !ligado
        }

    private suspend fun mandar(
        context: Context, codigo: String, uid: String, lote: List<Alteracao>, canal: CanalSms, dao: FilaDao,
    ): Boolean {
        val sms = escreverAlteracoes(codigo, uid, lote, canal.chave, codigoDaApp(context), catalogo()) ?: return false
        val saiu = canal.numeros.map { mandarSms(context, it, sms.texto) }.any { it }
        if (saiu) dao.saiuPorSms(codigo, sms.ids)
        val evento = if (saiu) "ENVIO_SMS" else "FALHA_SMS"
        lote.filter { it.id in sms.ids }.forEach { registar(evento, it, "bytes=${sms.texto.length}") }
        return saiu
    }

    suspend fun receber(context: Context, texto: String, codigo: String, dao: FilaDao) {
        val uid = Sessao.garantir()
        val chave = chave(codigo).jaGuardado() ?: return
        val sms = lerSms(texto, codigo, chave)
        val autor = sms?.let { quemMandou(it.autor, uid, membros(codigo).jaGuardado().orEmpty()) }
        if (sms == null || autor == null) {
            RegistoSync.evento("SMS_RECUSADO", "listas/$codigo")
            return
        }
        if (sms.recibos.isNotEmpty() && dao.chegouPorSms(codigo, uid, sms.recibos) > 0) {
            sms.recibos.forEach { RegistoSync.evento("OUTRO_SMS", "listas/$codigo/alteracoes/$it") }
        }
        if (sms.alteracoes.isNotEmpty()) juntarAsNovas(context, codigo, uid, autor, sms.alteracoes, chave, dao)
    }

    private suspend fun juntarAsNovas(
        context: Context, codigo: String, uid: String, autor: Membro,
        alteracoes: List<Alteracao>, chave: String, dao: FilaDao,
    ) {
        val produtos = catalogo()
        val completas = alteracoes.mapNotNull { completar(it, autor, produtos[it.produtoId]) }
        val linhas = dao.guardar(
            completas.map { NaFila(alteracao = it, chegada = Chegada.NO_OUTRO, sms = Sms.CHEGOU) }
        )
        val novas = completas.zip(linhas).filter { (_, linha) -> linha != -1L }.map { (alteracao, _) -> alteracao }
        if (novas.isEmpty()) return

        novas.forEach { registar("RECECAO_SMS", it) }
        val todas = dao.daLista(codigo).first().map { it.alteracao }
        val nomes = produtos.mapValues { it.value.nome } + artigosVossos(todas).associate { it.id to it.nome }
        val aviso = textoDoAviso(novas, nomes, todas)
        if (aviso.isNotEmpty()) avisar(context, "${autor.nome} mudou a lista", aviso)

        val numero = autor.numero
        if (numero != null && canal(context, codigo, uid).jaGuardado() != null) {
            val recibo = escreverRecibo(codigo, uid, novas.map { it.id }, chave, codigoDaApp(context))
            withTimeoutOrNull(5_000) { mandarSms(context, numero, recibo) }
        }
    }

    private suspend fun catalogo(): Map<String, Produto> =
        RepositorioProdutos.todos().jaGuardado().orEmpty().associateBy { it.id }

    private suspend fun <T> Flow<T>.jaGuardado(): T? = withTimeoutOrNull(3_000) { firstOrNull() }

    private fun <T> Flow<T>.insistir(): Flow<T> = retryWhen { _, _ ->
        delay(5_000)
        true
    }

    private fun registar(evento: String, alteracao: Alteracao, detalhe: String = "") = RegistoSync.evento(
        evento, "listas/${alteracao.codigo}/alteracoes/${alteracao.id}",
        "tipo=${alteracao.tipo} produto=${alteracao.produtoId} $detalhe".trim(),
    )
}

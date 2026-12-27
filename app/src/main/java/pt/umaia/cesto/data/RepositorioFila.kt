package pt.umaia.cesto.data

import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.database
import com.google.firebase.database.getValue
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import pt.umaia.cesto.data.model.Alteracao
import pt.umaia.cesto.data.model.Chegada
import pt.umaia.cesto.data.model.Historico
import pt.umaia.cesto.data.model.ItemJunto
import pt.umaia.cesto.data.model.ListaB
import pt.umaia.cesto.data.model.NaFila
import pt.umaia.cesto.data.model.Produto
import pt.umaia.cesto.data.model.TipoAlteracao

object RepositorioFila {

    private fun lista(codigo: String) = Firebase.database.reference.child("listas").child(codigo)

    private fun sitio(alteracao: Alteracao) = "listas/${alteracao.codigo}/alteracoes/${alteracao.id}"

    fun ver(codigo: String, uid: String, dao: FilaDao): Flow<ListaB> =
        dao.daLista(codigo).map { verLista(it, codigo, uid) }

    fun historico(codigo: String, uid: String, dao: FilaDao): Flow<Historico> =
        dao.daLista(codigo).map { fila -> verHistorico(fila.map { it.alteracao }, uid) }

    fun vossos(codigo: String, dao: FilaDao): Flow<List<Produto>> =
        dao.daLista(codigo).map { fila -> artigosVossos(fila.map { it.alteracao }) }

    suspend fun junto(codigo: String, produtoId: String, dao: FilaDao): ItemJunto? =
        juntar(dao.daLista(codigo).first().map { it.alteracao }).find { it.produtoId == produtoId }

    suspend fun religarLogo(internet: Flow<Boolean>) = religar(
        internet = internet,
        ligado = { ligacao().first() },
        ligar = {
            Firebase.database.goOffline()
            Firebase.database.goOnline()
        },
    )

    fun ligacao(): Flow<Boolean> =
        ouvir(Firebase.database.getReference(".info/connected")) { it.getValue<Boolean>() == true }

    suspend fun adicionar(
        codigo: String, produto: Produto, quantidade: Int, uid: String, nome: String, dao: FilaDao,
    ) = porNaFila(
        dao,
        Alteracao(
            id = novoId(), codigo = codigo, produtoId = produto.id, tipo = TipoAlteracao.ADICIONAR,
            autor = uid, autorNome = nome, hora = System.currentTimeMillis(),
            nome = produto.nome, emoji = produto.emoji, preco = produto.preco, quantidade = quantidade,
        ),
    )

    // visto é o que a pessoa tinha à frente: se entretanto o outro mudou, a junção resolve
    suspend fun mudar(
        codigo: String, visto: ItemJunto, novoNome: String, preco: Double, quantidade: Int,
        uid: String, nome: String, dao: FilaDao,
    ) {
        if (novoNome == visto.nome && preco == visto.preco && quantidade == visto.quantidade) return
        val duas = mudanca(
            visto, novoNome, preco, quantidade, codigo, uid, nome, listOf(novoId(), novoId()), System.currentTimeMillis(),
        )
        porNaFila(dao, *duas.toTypedArray())
    }

    suspend fun marcar(codigo: String, produtoId: String, uid: String, nome: String, dao: FilaDao) =
        alterar(codigo, produtoId, dao) { item, _ ->
            marcacao(item, codigo, uid, nome, novoId(), System.currentTimeMillis())
        }

    suspend fun desmarcar(codigo: String, produtoId: String, uid: String, nome: String, dao: FilaDao) =
        alterar(codigo, produtoId, dao) { item, alteracoes ->
            desmarcacao(item, alteracoes, codigo, uid, nome, novoId(), System.currentTimeMillis())
        }

    suspend fun remover(codigo: String, produtoId: String, uid: String, nome: String, dao: FilaDao) =
        alterar(codigo, produtoId, dao) { item, _ ->
            remocao(item, codigo, uid, nome, novoId(), System.currentTimeMillis())
        }

    suspend fun repor(codigo: String, produtoId: String, uid: String, nome: String, dao: FilaDao) =
        withContext(NonCancellable) {
            val fora = historico(codigo, uid, dao).first().fora.find { it.produtoId == produtoId }
            if (fora != null) porNaFila(dao, reposicao(fora, codigo, uid, nome, novoId(), System.currentTimeMillis()))
        }

    private suspend fun alterar(
        codigo: String, produtoId: String, dao: FilaDao,
        criar: (ItemJunto, List<Alteracao>) -> Alteracao,
    ) = withContext(NonCancellable) {
        val alteracoes = dao.daLista(codigo).first().map { it.alteracao }
        val item = juntar(alteracoes).find { it.produtoId == produtoId }
        if (item != null) porNaFila(dao, criar(item, alteracoes))
    }

    private suspend fun porNaFila(dao: FilaDao, vararg alteracoes: Alteracao) = withContext(NonCancellable) {
        alteracoes.forEach { registar("ENVIO", it) }
        dao.guardar(alteracoes.map { NaFila(alteracao = it, chegada = Chegada.NO_TELEMOVEL) })
        Unit
    }

    suspend fun enviar(dao: FilaDao) = enviarCadaLista(dao.listasPorEnviar()) { codigo -> enviarDaLista(codigo, dao) }

    private suspend fun enviarDaLista(codigo: String, dao: FilaDao) = enviarPorOrdem(
        maisAntiga = dao.maisAntigaPorEnviar(codigo).map { it?.alteracao },
        ligado = ligacao(),
        enviar = { alteracao ->
            lista(codigo).child("alteracoes").child(alteracao.id)
                .setValue(paraFirebase(alteracao)).await()
        },
        confirmar = { alteracao ->
            dao.chegouAoServidor(codigo, alteracao.id)
            registar("SERVIDOR", alteracao)
        },
        esperar = { delay(5_000) },
    )

    suspend fun receber(codigo: String, dao: FilaDao) {
        combine(
            ouvir(lista(codigo).child("alteracoes")) { dados -> dados.children.mapNotNull { ler(codigo, it) } },
            ouvir(lista(codigo).child("recebidas")) { dados ->
                dados.children.associate { recibos ->
                    recibos.key.orEmpty() to recibos.children.mapNotNull { it.key }.toSet()
                }
            },
        ) { alteracoes, recebidas -> alteracoes to recebidas }
            .retryWhen { _, _ ->
                delay(5_000)
                true
            }
            .collect { (alteracoes, recebidas) -> guardar(codigo, alteracoes, recebidas, dao) }
    }

    private suspend fun guardar(
        codigo: String, alteracoes: List<Alteracao>, recebidas: Map<String, Set<String>>, dao: FilaDao,
    ) {
        val uid = Sessao.garantir()
        val linhas = dao.guardar(alteracoes.map { alteracao ->
            val chegada = if (alteracao.autor == uid) Chegada.NO_SERVIDOR else Chegada.NO_OUTRO
            NaFila(alteracao = alteracao, chegada = chegada)
        })
        alteracoes.zip(linhas)
            .filter { (alteracao, linha) -> linha != -1L && alteracao.autor != uid }
            .forEach { (alteracao, _) -> registar("RECECAO", alteracao) }

        val leitura = lerServidor(uid, alteracoes, recebidas)
        if (leitura.recibosEmFalta.isNotEmpty()) {
            lista(codigo).child("recebidas").updateChildren(leitura.recibosEmFalta.associate { "$it/$uid" to true })
        }
        val porConfirmar = dao.porConfirmar(codigo).toSet()
        for (alteracao in alteracoes) {
            if (alteracao.id in porConfirmar && alteracao.id in leitura.vistasPeloOutro) {
                dao.chegouAoOutro(codigo, alteracao.id)
                registar("OUTRO", alteracao)
            }
        }
    }

    private fun ler(codigo: String, dados: DataSnapshot): Alteracao? {
        val campos = dados.value as? Map<*, *> ?: return null
        return daFirebase(codigo, dados.key ?: return null, campos)
    }

    private fun registar(evento: String, alteracao: Alteracao) =
        RegistoSync.evento(evento, sitio(alteracao), "tipo=${alteracao.tipo} produto=${alteracao.produtoId}")
}

package pt.umaia.cesto.ui.lista

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.database.database
import com.google.firebase.database.getValue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.launch
import pt.umaia.cesto.CestoApp
import pt.umaia.cesto.data.model.ModoSms
import pt.umaia.cesto.data.CATEGORIAS
import pt.umaia.cesto.data.Preferencias
import pt.umaia.cesto.data.RepositorioFila
import pt.umaia.cesto.data.RepositorioItens
import pt.umaia.cesto.data.RepositorioListas
import pt.umaia.cesto.data.RepositorioProdutos
import pt.umaia.cesto.data.RepositorioSms
import pt.umaia.cesto.data.Sessao
import pt.umaia.cesto.data.categoriaDe
import pt.umaia.cesto.data.comTodas
import pt.umaia.cesto.data.model.Abordagem
import pt.umaia.cesto.data.model.EstadoDoItem
import pt.umaia.cesto.data.model.ItemLista
import pt.umaia.cesto.data.mandaSms
import pt.umaia.cesto.data.ouvir
import pt.umaia.cesto.data.simplificar

private const val TEMPO_PARA_REPOR = 10_000L

// faltam é null se só lá estiver o que saiu
data class GrupoDaLista(val categoria: String, val linhas: List<ItemLista>, val faltam: Int?)

data class ListaEstado(
    val codigo: String = "",
    val nome: String = "",
    val uid: String = "",
    val itens: List<ItemLista> = emptyList(),
    val online: Boolean? = null,
    val carregado: Boolean = false,
    val estados: Map<String, EstadoDoItem> = emptyMap(),
    val outrosMembros: List<String> = emptyList(),
    val avisosAceites: Set<String> = emptySet(),
    val temSms: Boolean = false,
    val smsPronto: Boolean = false,
    val perguntarSms: Boolean = false,
    val temHistorico: Boolean = false,
    val removidos: List<ItemLista> = emptyList(),
    val ordem: List<String> = CATEGORIAS,
    val escolhidas: Map<String, String> = emptyMap(),
    val catalogo: Map<String, String>? = null,
) {
    val linhas: List<ItemLista>
        get() = (itens + removidos.filter(::saiu)).sortedWith(compareBy({ simplificar(it.nome) }, { it.produtoId }))

    // removido há pouco, e ninguém o repôs
    fun saiu(item: ItemLista): Boolean =
        itens.none { it.produtoId == item.produtoId } && removidos.any { it.produtoId == item.produtoId }

    val grupos: List<GrupoDaLista>
        get() {
            val porCategoria = linhas.groupBy { categoriaDe(it.produtoId, escolhidas, catalogo.orEmpty()) }
            return comTodas(ordem, porCategoria.keys).mapNotNull { categoria ->
                val dela = porCategoria[categoria] ?: return@mapNotNull null
                val naLista = dela.filterNot(::saiu)
                GrupoDaLista(categoria, dela, if (naLista.isEmpty()) null else naLista.count { !it.apanhado })
            }
        }

    val total: Double
        get() = itens.sumOf { it.subtotal }

    val noCarrinho: Int
        get() = itens.count { it.apanhado }

    val semPreco: Int
        get() = itens.count { it.preco == 0.0 }

    val aDobrar: ItemLista?
        get() = itens.firstOrNull { item ->
            val aviso = estados[item.produtoId]?.aviso
            aviso != null && aviso !in avisosAceites
        }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ListaViewModel(app: Application) : AndroidViewModel(app) {

    private val preferencias = Preferencias(app)
    private val baseDados = (app as CestoApp).baseDados
    private var abordagem = Abordagem.A

    var estado by mutableStateOf(ListaEstado())
        private set

    init {
        viewModelScope.launch {
            val lista = preferencias.lista.filterNotNull().first()
            abordagem = lista.abordagem
            estado = estado.copy(
                codigo = lista.codigo, nome = lista.nome, temHistorico = lista.abordagem == Abordagem.B,
            )
            when (lista.abordagem) {
                Abordagem.A -> baseDados.itens().daLista(lista.codigo)
                    .collect { estado = estado.copy(itens = it, carregado = true) }

                Abordagem.B -> verB(lista.codigo)
            }
        }
        viewModelScope.launch { preferencias.ordem.collect { estado = estado.copy(ordem = it) } }
        viewModelScope.launch { preferencias.escolhidas.collect { estado = estado.copy(escolhidas = it) } }
        viewModelScope.launch {
            RepositorioProdutos.todos()
                .retryWhen { _, _ ->
                    delay(5_000)
                    true
                }
                .collect { produtos -> estado = estado.copy(catalogo = produtos.associate { it.id to it.categoria }) }
        }
        // sem catálogo guardado, a lista não fica à espera dele
        viewModelScope.launch {
            delay(1_500)
            if (estado.catalogo == null) estado = estado.copy(catalogo = emptyMap())
        }
        viewModelScope.launch {
            val uid = runCatching { Sessao.garantir() }.getOrNull()
            if (uid != null) estado = estado.copy(uid = uid)
        }
        viewModelScope.launch {
            ouvir(Firebase.database.getReference(".info/connected")) { it.getValue<Boolean>() == true }
                .mapLatest { ligado ->
                    if (!ligado) delay(3_000)
                    ligado
                }
                .retryWhen { _, _ ->
                    delay(5_000)
                    true
                }
                .collect { ligado -> estado = estado.copy(online = ligado) }
        }
    }

    private suspend fun verB(codigo: String) {
        val uid = Sessao.garantir()
        viewModelScope.launch {
            preferencias.avisosAceites.collect { estado = estado.copy(avisosAceites = it) }
        }
        viewModelScope.launch {
            RepositorioListas.nomes(codigo)
                .retryWhen { _, _ ->
                    delay(5_000)
                    true
                }
                .collect { nomes -> estado = estado.copy(outrosMembros = (nomes - uid).values.toList()) }
        }
        if (mandaSms(getApplication())) viewModelScope.launch { verSms(codigo, uid) }
        RepositorioFila.ver(codigo, uid, baseDados.fila())
            .collect { estado = estado.copy(itens = it.itens, estados = it.estados, carregado = true) }
    }

    private suspend fun verSms(codigo: String, uid: String) {
        combine(
            RepositorioSms.chave(codigo),
            RepositorioSms.canal(getApplication(), codigo, uid),
            preferencias.modoSms,
        ) { chave, canal, modo ->
            estado = estado.copy(
                temSms = chave != null,
                smsPronto = canal != null,
                perguntarSms = chave != null && modo == null,
            )
        }.collect()
    }

    fun ficamOsDois(item: ItemLista) {
        val aviso = estado.estados[item.produtoId]?.aviso ?: return
        viewModelScope.launch { preferencias.aceitarAviso(aviso) }
    }

    fun marcar(item: ItemLista) {
        if (estado.codigo.isEmpty() || estado.uid.isEmpty()) return
        when (abordagem) {
            Abordagem.A ->
                if (item.apanhado) RepositorioItens.desmarcar(estado.codigo, item)
                else RepositorioItens.marcar(estado.codigo, item, estado.uid, estado.nome)

            Abordagem.B -> viewModelScope.launch {
                val fila = baseDados.fila()
                if (item.apanhado) RepositorioFila.desmarcar(estado.codigo, item.produtoId, estado.uid, estado.nome, fila)
                else RepositorioFila.marcar(estado.codigo, item.produtoId, estado.uid, estado.nome, fila)
            }
        }
    }

    fun remover(item: ItemLista) {
        if (estado.codigo.isEmpty() || estado.uid.isEmpty()) return
        when (abordagem) {
            Abordagem.A -> RepositorioItens.remover(estado.codigo, item)
            Abordagem.B -> viewModelScope.launch {
                estado = estado.copy(removidos = estado.removidos.filter { it.produtoId != item.produtoId } + item)
                RepositorioFila.remover(estado.codigo, item.produtoId, estado.uid, estado.nome, baseDados.fila())
                delay(TEMPO_PARA_REPOR)
                estado = estado.copy(removidos = estado.removidos.filter { it !== item })
            }
        }
    }

    fun repor(item: ItemLista) {
        viewModelScope.launch {
            RepositorioFila.repor(estado.codigo, item.produtoId, estado.uid, estado.nome, baseDados.fila())
        }
    }
}

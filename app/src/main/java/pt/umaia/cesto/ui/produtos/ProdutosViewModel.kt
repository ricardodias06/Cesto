package pt.umaia.cesto.ui.produtos

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.launch
import pt.umaia.cesto.CestoApp
import pt.umaia.cesto.data.LETRAS_DO_NOME
import pt.umaia.cesto.data.Preferencias
import pt.umaia.cesto.data.RepositorioFila
import pt.umaia.cesto.data.RepositorioProdutos
import pt.umaia.cesto.data.model.Abordagem
import pt.umaia.cesto.data.model.Produto
import pt.umaia.cesto.data.simplificar
import java.text.Collator
import java.util.Locale

const val TODOS = "Todos"
const val PROMOCOES = "Promoções"
const val VOSSOS = "Os vossos artigos"

data class ProdutosEstado(
    val aCarregar: Boolean = false,
    val erro: String? = null,
    val produtos: List<Produto> = emptyList(),
    val filtro: String = TODOS,
    val vossos: List<Produto> = emptyList(),
    val procura: String = "",
    val podeJuntar: Boolean = false,
) {
    val filtros: List<String>
        get() = listOf(TODOS, PROMOCOES) + produtos.map { it.categoria }.distinct()

    val visiveis: List<Produto>
        get() = when (filtro) {
            TODOS -> produtos
            PROMOCOES -> produtos.filter { it.emPromocao }
            else -> produtos.filter { it.categoria == filtro }
        }

    val grupos: Map<String, List<Produto>>
        get() {
            val doCatalogo = visiveis.groupBy { it.categoria }
            return if (filtro == TODOS && vossos.isNotEmpty()) mapOf(VOSSOS to vossos) + doCatalogo else doCatalogo
        }

    val achados: List<Produto>
        get() {
            val palavras = simplificar(procura).split(" ")
            return (vossos + produtos).filter { produto ->
                val nome = simplificar(produto.nome)
                palavras.all { it in nome }
            }
        }

    // o que se escreveu, se ainda não existir e se puder juntar
    val novo: String?
        get() {
            val escrito = procura.trim().take(LETRAS_DO_NOME).trim()
            val jaExiste = achados.any { simplificar(it.nome) == simplificar(escrito) }
            return if (!podeJuntar || escrito.isEmpty() || jaExiste) null else escrito.replaceFirstChar { it.uppercase() }
        }
}

class ProdutosViewModel(app: Application) : AndroidViewModel(app) {

    var estado by mutableStateOf(ProdutosEstado(aCarregar = true))
        private set

    init {
        viewModelScope.launch {
            RepositorioProdutos.todos()
                .retryWhen { _, _ ->
                    mostrarErro()
                    delay(5_000)
                    true
                }
                .collect { lista ->
                    estado = estado.copy(aCarregar = false, erro = null, produtos = ordenar(lista))
                }
        }
        viewModelScope.launch {
            val lista = Preferencias(getApplication()).lista.filterNotNull().first()
            if (lista.abordagem == Abordagem.A) return@launch
            estado = estado.copy(podeJuntar = true)
            RepositorioFila.vossos(lista.codigo, getApplication<CestoApp>().baseDados.fila())
                .collect { estado = estado.copy(vossos = it) }
        }
        viewModelScope.launch {
            delay(10_000)
            if (estado.aCarregar) mostrarErro()
        }
    }

    fun escolherFiltro(filtro: String) {
        estado = estado.copy(filtro = filtro)
    }

    fun procurar(texto: String) {
        estado = estado.copy(procura = texto)
    }

    private fun mostrarErro() {
        if (estado.produtos.isEmpty()) {
            estado = estado.copy(aCarregar = false, erro = "Não foi possível carregar os produtos.")
        }
    }
}

private val ordemPortuguesa = Collator.getInstance(Locale.forLanguageTag("pt-PT"))

fun ordenar(produtos: List<Produto>): List<Produto> =
    produtos.sortedWith(
        compareBy<Produto, String>(ordemPortuguesa) { it.categoria }
            .thenBy(ordemPortuguesa) { it.nome }
    )

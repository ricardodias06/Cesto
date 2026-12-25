package pt.umaia.cesto.ui.produtos

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.launch
import pt.umaia.cesto.data.RepositorioProdutos
import pt.umaia.cesto.data.model.Produto
import java.text.Collator
import java.util.Locale

const val TODOS = "Todos"
const val PROMOCOES = "Promoções"

data class ProdutosEstado(
    val aCarregar: Boolean = false,
    val erro: String? = null,
    val produtos: List<Produto> = emptyList(),
    val filtro: String = TODOS,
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
        get() = visiveis.groupBy { it.categoria }
}

class ProdutosViewModel : ViewModel() {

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
            delay(10_000)
            if (estado.aCarregar) mostrarErro()
        }
    }

    fun escolherFiltro(filtro: String) {
        estado = estado.copy(filtro = filtro)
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

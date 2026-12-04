package pt.umaia.cesto.ui.produtos

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import pt.umaia.cesto.data.ProdutosFalsos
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
}

class ProdutosViewModel : ViewModel() {

    var estado by mutableStateOf(ProdutosEstado(produtos = ordenar(ProdutosFalsos.lista)))
        private set

    fun escolherFiltro(filtro: String) {
        estado = estado.copy(filtro = filtro)
    }
}

private val ordemPortuguesa = Collator.getInstance(Locale.forLanguageTag("pt-PT"))

fun ordenar(produtos: List<Produto>): List<Produto> =
    produtos.sortedWith(
        compareBy<Produto, String>(ordemPortuguesa) { it.categoria }
            .thenBy(ordemPortuguesa) { it.nome }
    )
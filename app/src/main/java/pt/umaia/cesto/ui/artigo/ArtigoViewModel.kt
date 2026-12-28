package pt.umaia.cesto.ui.artigo

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import pt.umaia.cesto.CestoApp
import pt.umaia.cesto.data.CATEGORIAS
import pt.umaia.cesto.data.LETRAS_DO_NOME
import pt.umaia.cesto.data.OUTROS
import pt.umaia.cesto.data.Preferencias
import pt.umaia.cesto.data.RepositorioFila
import pt.umaia.cesto.data.RepositorioProdutos
import pt.umaia.cesto.data.Sessao
import pt.umaia.cesto.data.categoriaDe
import pt.umaia.cesto.data.eVosso
import pt.umaia.cesto.data.escreverPreco
import pt.umaia.cesto.data.idDoArtigo
import pt.umaia.cesto.data.lerPreco
import pt.umaia.cesto.data.model.ItemJunto
import pt.umaia.cesto.data.model.Produto
import pt.umaia.cesto.data.simplificar

data class ArtigoEstado(
    val nome: String = "",
    val preco: String = "",
    val quantidade: Int = 1,
    val mudar: Boolean = false,
    val vosso: Boolean = true,
    val precoNoCatalogo: Double? = null,
    val pronto: Boolean = true,
    val erroNome: String? = null,
    val erroPreco: String? = null,
    val categoria: String = OUTROS,
    val categorias: List<String> = CATEGORIAS,
) {
    // null se estiver mal escrito; vazio é sem preço, ou o do catálogo
    val precoFinal: Double?
        get() = if (preco.isBlank()) precoNoCatalogo ?: 0.0 else lerPreco(preco)

    val total: Double?
        get() = precoFinal?.takeIf { it > 0 }?.times(quantidade)

    val semErros: Boolean
        get() = erroNome == null && erroPreco == null

    fun comErros() = copy(
        erroNome = if (nome.isBlank()) "Escreve o nome do artigo." else null,
        erroPreco = if (precoFinal == null) "Escreve o preço assim: 2,49" else null,
    )
}

// serve para juntar um artigo novo (rota com nome) e para mudar um da lista (rota com id)
class ArtigoViewModel(app: Application, argumentos: SavedStateHandle) : AndroidViewModel(app) {

    private val id: String? = argumentos["id"]
    private val preferencias = Preferencias(app)
    private val fila = (app as CestoApp).baseDados.fila()
    private var visto: ItemJunto? = null
    private var aGuardar = false
    private var escolheu = false

    var estado by mutableStateOf(ArtigoEstado(nome = argumentos["nome"] ?: "", mudar = id != null, pronto = id == null))
        private set

    init {
        viewModelScope.launch {
            val codigo = preferencias.lista.filterNotNull().first().codigo
            estado = estado.copy(categorias = preferencias.ordem.first())
            if (id != null) abrir(codigo, id) else {
                val igual = igual(codigo)
                igual?.let { mudarPreco(escreverPreco(it.preco)) }
                mostrarCategoria(igual?.id ?: idDoArtigo(estado.nome), null)
            }
        }
    }

    private suspend fun abrir(codigo: String, id: String) {
        val item = RepositorioFila.junto(codigo, id, fila) ?: return
        visto = item
        estado = estado.copy(
            nome = item.nome, preco = escreverPreco(item.preco), quantidade = item.quantidade,
            vosso = eVosso(id), pronto = true,
        )
        mostrarCategoria(id, null)
        if (eVosso(id)) return
        val doCatalogo = withTimeoutOrNull(3_000) { RepositorioProdutos.um(id).first() }
        estado = estado.copy(precoNoCatalogo = doCatalogo?.preco ?: item.preco)
        mostrarCategoria(id, doCatalogo)
    }

    private suspend fun mostrarCategoria(id: String, doCatalogo: Produto?) {
        val catalogo = mapOf(id to doCatalogo?.categoria.orEmpty())
        if (!escolheu) estado = estado.copy(categoria = categoriaDe(id, preferencias.escolhidas.first(), catalogo))
    }

    fun escolherCategoria(categoria: String) {
        escolheu = true
        estado = estado.copy(categoria = categoria)
    }

    // um artigo que já escreveram, com este nome
    private suspend fun igual(codigo: String): Produto? =
        RepositorioFila.vossos(codigo, fila).first().find { simplificar(it.nome) == simplificar(estado.nome) }

    fun mudarNome(nome: String) {
        estado = estado.copy(nome = nome.take(LETRAS_DO_NOME), erroNome = null)
    }

    fun mudarPreco(preco: String) {
        estado = estado.copy(preco = preco.take(8), erroPreco = null)
    }

    fun aumentar() {
        if (estado.quantidade < 99) estado = estado.copy(quantidade = estado.quantidade + 1)
    }

    fun diminuir() {
        if (estado.quantidade > 1) estado = estado.copy(quantidade = estado.quantidade - 1)
    }

    fun guardar(depois: () -> Unit) {
        estado = estado.comErros()
        val preco = estado.precoFinal
        if (!estado.semErros || preco == null || aGuardar) return
        aGuardar = true
        viewModelScope.launch {
            val lista = preferencias.lista.filterNotNull().first()
            val uid = Sessao.garantir()
            val nome = estado.nome.trim()
            val item = visto
            val produtoId = item?.produtoId ?: igual(lista.codigo)?.id ?: idDoArtigo(nome)
            if (escolheu || eVosso(produtoId)) preferencias.guardarCategoria(produtoId, estado.categoria)
            if (item != null) {
                RepositorioFila.mudar(lista.codigo, item, nome, preco, estado.quantidade, uid, lista.nome, fila)
            } else {
                val produto = Produto(produtoId, nome, preco, emoji = "")
                RepositorioFila.adicionar(lista.codigo, produto, estado.quantidade, uid, lista.nome, fila)
            }
            depois()
        }
    }
}

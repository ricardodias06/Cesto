package pt.umaia.cesto.ui.detalhe

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import pt.umaia.cesto.data.ProdutosFalsos
import pt.umaia.cesto.data.model.Produto

data class DetalheEstado(
    val produto: Produto? = null,
    val quantidade: Int = 1,
) {
    val total: Double
        get() = (produto?.preco ?: 0.0) * quantidade
}

class DetalheViewModel(argumentos: SavedStateHandle) : ViewModel() {

    private val id: String = argumentos["id"] ?: ""

    var estado by mutableStateOf(DetalheEstado(produto = ProdutosFalsos.lista.find { it.id == id }))
        private set

    fun aumentar() {
        if (estado.quantidade < 99) estado = estado.copy(quantidade = estado.quantidade + 1)
    }

    fun diminuir() {
        if (estado.quantidade > 1) estado = estado.copy(quantidade = estado.quantidade - 1)
    }
}
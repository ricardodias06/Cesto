package pt.umaia.cesto.ui.detalhe

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.launch
import pt.umaia.cesto.CestoApp
import pt.umaia.cesto.data.Preferencias
import pt.umaia.cesto.data.RepositorioFila
import pt.umaia.cesto.data.RepositorioItens
import pt.umaia.cesto.data.RepositorioProdutos
import pt.umaia.cesto.data.Sessao
import pt.umaia.cesto.data.model.Abordagem
import pt.umaia.cesto.data.model.Produto

data class DetalheEstado(
    val produto: Produto? = null,
    val quantidade: Int = 1,
) {
    val total: Double
        get() = (produto?.preco ?: 0.0) * quantidade
}

class DetalheViewModel(app: Application, argumentos: SavedStateHandle) : AndroidViewModel(app) {

    private val id: String = argumentos["id"] ?: ""
    private val preferencias = Preferencias(app)
    private val baseDados = (app as CestoApp).baseDados

    var estado by mutableStateOf(DetalheEstado())
        private set

    init {
        viewModelScope.launch {
            RepositorioProdutos.um(id)
                .retryWhen { _, _ ->
                    delay(5_000)
                    true
                }
                .collect { produto -> estado = estado.copy(produto = produto) }
        }
    }

    fun aumentar() {
        if (estado.quantidade < 99) estado = estado.copy(quantidade = estado.quantidade + 1)
    }

    fun diminuir() {
        if (estado.quantidade > 1) estado = estado.copy(quantidade = estado.quantidade - 1)
    }

    private var aAdicionar = false

    fun adicionar(depois: () -> Unit) {
        val produto = estado.produto ?: return
        if (aAdicionar) return
        aAdicionar = true
        viewModelScope.launch {
            val lista = preferencias.lista.first() ?: return@launch
            when (lista.abordagem) {
                Abordagem.A -> RepositorioItens.adicionar(lista.codigo, produto, estado.quantidade, baseDados.itens())
                Abordagem.B -> RepositorioFila.adicionar(
                    lista.codigo, produto, estado.quantidade, Sessao.garantir(), lista.nome, baseDados.fila(),
                )
            }
            depois()
        }
    }
}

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
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.launch
import pt.umaia.cesto.CestoApp
import pt.umaia.cesto.data.Preferencias
import pt.umaia.cesto.data.RepositorioItens
import pt.umaia.cesto.data.Sessao
import pt.umaia.cesto.data.model.ItemLista
import pt.umaia.cesto.data.ouvir

data class ListaEstado(
    val codigo: String = "",
    val nome: String = "",
    val uid: String = "",
    val itens: List<ItemLista> = emptyList(),
    val online: Boolean = true,
    val carregado: Boolean = false,
) {
    val total: Double
        get() = itens.sumOf { it.subtotal }

    val noCarrinho: Int
        get() = itens.count { it.apanhado }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ListaViewModel(app: Application) : AndroidViewModel(app) {

    private val preferencias = Preferencias(app)
    private val dao = (app as CestoApp).baseDados.itens()

    var estado by mutableStateOf(ListaEstado())
        private set

    init {
        viewModelScope.launch {
            val lista = preferencias.lista.filterNotNull().first()
            estado = estado.copy(codigo = lista.codigo, nome = lista.nome)
            dao.daLista(lista.codigo).collect { itens -> estado = estado.copy(itens = itens, carregado = true) }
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

    fun marcar(item: ItemLista) {
        if (estado.codigo.isEmpty() || estado.uid.isEmpty()) return
        if (item.apanhado) {
            RepositorioItens.desmarcar(estado.codigo, item)
        } else {
            RepositorioItens.marcar(estado.codigo, item, estado.uid, estado.nome)
        }
    }

    fun remover(item: ItemLista) {
        if (estado.codigo.isEmpty()) return
        RepositorioItens.remover(estado.codigo, item)
    }

    fun sair(depois: () -> Unit) {
        viewModelScope.launch {
            val codigo = estado.codigo
            preferencias.esquecer()
            if (codigo.isNotEmpty()) dao.apagarLista(codigo)
            depois()
        }
    }
}

package pt.umaia.cesto.ui.historico

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import pt.umaia.cesto.CestoApp
import pt.umaia.cesto.data.Preferencias
import pt.umaia.cesto.data.RepositorioFila
import pt.umaia.cesto.data.Sessao
import pt.umaia.cesto.data.model.Fora
import pt.umaia.cesto.data.model.Historico

class HistoricoViewModel(app: Application) : AndroidViewModel(app) {

    private val preferencias = Preferencias(app)
    private val fila = (app as CestoApp).baseDados.fila()

    // null enquanto não se leu a fila
    var historico by mutableStateOf<Historico?>(null)
        private set

    init {
        viewModelScope.launch {
            val lista = preferencias.lista.filterNotNull().first()
            RepositorioFila.historico(lista.codigo, Sessao.garantir(), fila).collect { historico = it }
        }
    }

    fun repor(fora: Fora) {
        viewModelScope.launch {
            val lista = preferencias.lista.filterNotNull().first()
            RepositorioFila.repor(lista.codigo, fora.produtoId, Sessao.garantir(), lista.nome, fila)
        }
    }
}

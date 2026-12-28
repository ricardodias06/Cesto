package pt.umaia.cesto.ui.opcoes

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.launch
import pt.umaia.cesto.CestoApp
import pt.umaia.cesto.data.Preferencias
import pt.umaia.cesto.data.RepositorioListas
import pt.umaia.cesto.data.RepositorioSms
import pt.umaia.cesto.data.Sessao
import pt.umaia.cesto.data.mandaSms
import pt.umaia.cesto.data.model.Abordagem
import pt.umaia.cesto.data.model.ModoSms
import pt.umaia.cesto.data.mover

data class OpcoesEstado(
    val codigo: String = "",
    val nome: String = "",
    val outros: List<String> = emptyList(),
    val temSms: Boolean = false,
    val smsLigado: Boolean = false,
    val ordem: List<String> = emptyList(),
)

// serve os ecrãs das opções e da ordem das categorias
class OpcoesViewModel(app: Application) : AndroidViewModel(app) {

    private val preferencias = Preferencias(app)
    private val baseDados = (app as CestoApp).baseDados

    var estado by mutableStateOf(OpcoesEstado())
        private set

    init {
        viewModelScope.launch { preferencias.ordem.collect { estado = estado.copy(ordem = it) } }
        viewModelScope.launch {
            preferencias.modoSms.collect { estado = estado.copy(smsLigado = it == ModoSms.LIGADO) }
        }
        viewModelScope.launch {
            val lista = preferencias.lista.filterNotNull().first()
            estado = estado.copy(codigo = lista.codigo, nome = lista.nome)
            if (lista.abordagem == Abordagem.B && mandaSms(app)) launch {
                RepositorioSms.chave(lista.codigo).insistir().collect { estado = estado.copy(temSms = it != null) }
            }
            val uid = Sessao.garantir()
            RepositorioListas.nomes(lista.codigo).insistir()
                .collect { nomes -> estado = estado.copy(outros = (nomes - uid).values.sorted()) }
        }
    }

    private fun <T> Flow<T>.insistir(): Flow<T> = retryWhen { _, _ ->
        delay(5_000)
        true
    }

    fun mover(categoria: String, passo: Int) {
        estado = estado.copy(ordem = mover(estado.ordem, categoria, passo))
        viewModelScope.launch { preferencias.guardarOrdem(estado.ordem) }
    }

    fun sair(depois: () -> Unit) {
        viewModelScope.launch {
            val codigo = estado.codigo
            if (estado.temSms) RepositorioSms.guardarNumero(codigo, Sessao.garantir(), null)
            preferencias.esquecer()
            if (codigo.isNotEmpty()) {
                baseDados.itens().apagarLista(codigo)
                baseDados.fila().apagarEnviadas(codigo)
            }
            depois()
        }
    }
}

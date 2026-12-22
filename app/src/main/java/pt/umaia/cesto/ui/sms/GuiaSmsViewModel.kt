package pt.umaia.cesto.ui.sms

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import pt.umaia.cesto.data.Preferencias
import pt.umaia.cesto.data.RepositorioSms
import pt.umaia.cesto.data.Sessao
import pt.umaia.cesto.data.escutarSms
import pt.umaia.cesto.data.limparNumero
import pt.umaia.cesto.data.model.ModoSms
import pt.umaia.cesto.data.numeroValido
import pt.umaia.cesto.data.podeMandarSms

data class GuiaSmsEstado(
    val numero: String = "",
    val ligado: Boolean = false,
    val permitido: Boolean = false,
    val erroNumero: String? = null,
    val erroPermissao: String? = null,
)

class GuiaSmsViewModel(private val app: Application) : AndroidViewModel(app) {

    private val preferencias = Preferencias(app)

    var estado by mutableStateOf(GuiaSmsEstado(permitido = podeMandarSms(app)))
        private set

    init {
        viewModelScope.launch {
            val numero = preferencias.numero.first().orEmpty()
            val modo = preferencias.modoSms.first()
            estado = estado.copy(numero = numero, ligado = modo == ModoSms.LIGADO && estado.permitido)
            if (modo == null) preferencias.guardarModoSms(ModoSms.DESLIGADO)
        }
    }

    fun mudarNumero(texto: String) {
        estado = estado.copy(numero = texto.take(20), erroNumero = null)
    }

    fun guardarNumero(depois: () -> Unit) {
        val numero = limparNumero(estado.numero)
        if (numero.isNotEmpty() && !numeroValido(numero)) {
            estado = estado.copy(erroNumero = "Esse número não parece certo. Escreve só algarismos.")
            return
        }
        viewModelScope.launch {
            mudar(numero, if (estado.permitido) ModoSms.LIGADO else ModoSms.SO_RECEBE)
            escutarSms(app)
            depois()
        }
    }

    fun permitido() {
        estado = estado.copy(permitido = true)
        viewModelScope.launch { preferencias.guardarModoSms(ModoSms.LIGADO) }
    }

    fun recusado() {
        estado = estado.copy(erroPermissao = "O Android ainda está a bloquear. Confirma os passos 1 a 3 e tenta outra vez.")
    }

    fun desligar(depois: () -> Unit) {
        viewModelScope.launch {
            mudar("", ModoSms.DESLIGADO)
            depois()
        }
    }

    private suspend fun mudar(numero: String, modo: ModoSms) {
        val lista = preferencias.lista.first() ?: return
        RepositorioSms.guardarNumero(lista.codigo, Sessao.garantir(), numero.ifEmpty { null })
        preferencias.guardarNumero(numero)
        preferencias.guardarModoSms(modo)
    }
}

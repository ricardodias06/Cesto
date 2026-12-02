package pt.umaia.cesto.ui.entrada

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

enum class CampoEntrada { NOME, CODIGO }

data class EntradaEstado(
    val aVerificar: Boolean = false,
    val nome: String = "",
    val codigo: String = "",
    val aTrabalhar: Boolean = false,
    val erro: String? = null,
    val campoComErro: CampoEntrada? = null,
    val pronto: Boolean = false,
)

class EntradaViewModel : ViewModel() {

    var estado by mutableStateOf(EntradaEstado())
        private set

    fun mudarNome(novo: String) {
        estado = estado.copy(nome = novo.take(20), erro = null, campoComErro = null)
    }

    fun mudarCodigo(novo: String) {
        estado = estado.copy(codigo = novo.trim().uppercase().take(6), erro = null, campoComErro = null)
    }

    fun criarLista() {
        if (!nomeValido()) return
        estado = estado.copy(pronto = true)
    }

    fun entrarNaLista() {
        if (!nomeValido()) return
        if (estado.codigo.length != 6) {
            mostrarErro("O código tem 6 caracteres.", CampoEntrada.CODIGO)
            return
        }
        estado = estado.copy(pronto = true)
    }

    private fun nomeValido(): Boolean {
        if (estado.nome.isBlank()) {
            mostrarErro("Escreve o teu nome primeiro.", CampoEntrada.NOME)
            return false
        }
        return true
    }

    private fun mostrarErro(mensagem: String, campo: CampoEntrada?) {
        estado = estado.copy(aTrabalhar = false, erro = mensagem, campoComErro = campo)
    }
}
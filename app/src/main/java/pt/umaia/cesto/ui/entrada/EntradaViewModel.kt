package pt.umaia.cesto.ui.entrada

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

data class EntradaEstado(
    val aVerificar: Boolean = false,
    val nome: String = "Pessoa 1",
    val codigo: String = "",
    val aTrabalhar: Boolean = false,
    val erro: String? = null,
    val pronto: Boolean = false,
)

class EntradaViewModel : ViewModel() {

    var estado by mutableStateOf(EntradaEstado())
        private set

    fun mudarNome(novo: String) {
        estado = estado.copy(nome = novo.take(20), erro = null)
    }

    fun mudarCodigo(novo: String) {
        estado = estado.copy(codigo = novo.trim().uppercase().take(6), erro = null)
    }

    fun criarLista() {
        if (estado.nome.isBlank()) {
            estado = estado.copy(erro = "Escreve o teu nome primeiro.")
            return
        }
        estado = estado.copy(pronto = true)
    }

    fun entrarNaLista() {
        if (estado.nome.isBlank()) {
            estado = estado.copy(erro = "Escreve o teu nome primeiro.")
            return
        }
        if (estado.codigo.length != 6) {
            estado = estado.copy(erro = "O código tem 6 caracteres.")
            return
        }
        estado = estado.copy(pronto = true)
    }
}
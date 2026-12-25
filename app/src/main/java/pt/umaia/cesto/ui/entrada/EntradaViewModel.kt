package pt.umaia.cesto.ui.entrada

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import pt.umaia.cesto.data.ListaNaoExiste
import pt.umaia.cesto.data.Preferencias
import pt.umaia.cesto.data.RepositorioListas
import pt.umaia.cesto.data.SemLigacao
import pt.umaia.cesto.data.limparCodigo
import pt.umaia.cesto.data.model.Abordagem

enum class CampoEntrada { NOME, CODIGO }

data class EntradaEstado(
    val aVerificar: Boolean = false,
    val nome: String = "",
    val codigo: String = "",
    val aTrabalhar: Boolean = false,
    val aEntrar: Boolean = false,
    val erro: String? = null,
    val campoComErro: CampoEntrada? = null,
    val pronto: Boolean = false,
)

class EntradaViewModel(app: Application) : AndroidViewModel(app) {

    private val preferencias = Preferencias(app)
    private var abordagem = Abordagem.B

    var estado by mutableStateOf(EntradaEstado(aVerificar = true))
        private set

    init {
        viewModelScope.launch {
            val guardada = preferencias.lista.first()
            estado = if (guardada == null) {
                estado.copy(aVerificar = false)
            } else {
                estado.copy(aVerificar = false, nome = guardada.nome, codigo = guardada.codigo, pronto = true)
            }
        }
    }

    fun mudarNome(novo: String) {
        estado = estado.copy(nome = novo.take(20), erro = null, campoComErro = null)
    }

    fun mudarCodigo(novo: String) {
        estado = estado.copy(codigo = limparCodigo(novo), erro = null, campoComErro = null)
    }

    fun trocarAbordagem(): Abordagem {
        abordagem = if (abordagem == Abordagem.A) Abordagem.B else Abordagem.A
        return abordagem
    }

    fun criarLista() {
        if (estado.aTrabalhar || !nomeValido()) return
        trabalhar {
            val nome = estado.nome.trim()
            val codigo = RepositorioListas.criar(nome, abordagem)
            preferencias.guardar(nome, codigo, abordagem)
            estado = estado.copy(codigo = codigo, aTrabalhar = false, pronto = true)
        }
    }

    fun entrarNaLista() {
        if (estado.aTrabalhar || !nomeValido()) return
        if (estado.codigo.length != 6) {
            mostrarErro("O código tem 6 caracteres.", CampoEntrada.CODIGO)
            return
        }
        trabalhar(aEntrar = true) {
            val nome = estado.nome.trim()
            val daLista = RepositorioListas.entrar(nome, estado.codigo)
            preferencias.guardar(nome, estado.codigo, daLista)
            estado = estado.copy(aTrabalhar = false, pronto = true)
        }
    }

    private fun trabalhar(aEntrar: Boolean = false, acao: suspend () -> Unit) {
        estado = estado.copy(aTrabalhar = true, aEntrar = aEntrar, erro = null, campoComErro = null)
        viewModelScope.launch {
            try {
                acao()
            } catch (e: CancellationException) {
                throw e
            } catch (e: SemLigacao) {
                mostrarErro("Sem ligação à internet. Tenta outra vez.", null)
            } catch (e: ListaNaoExiste) {
                mostrarErro("Não existe nenhuma lista com esse código.", CampoEntrada.CODIGO)
            } catch (e: Exception) {
                mostrarErro("Algo correu mal. Tenta outra vez.", null)
            }
        }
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

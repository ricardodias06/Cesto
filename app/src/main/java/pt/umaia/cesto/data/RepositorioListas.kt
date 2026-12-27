package pt.umaia.cesto.data

import com.google.firebase.Firebase
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.database.DatabaseException
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ServerValue
import com.google.firebase.database.database
import com.google.firebase.database.getValue
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import pt.umaia.cesto.data.model.Abordagem

class SemLigacao : Exception()
class ListaNaoExiste : Exception()

const val LETRAS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

fun novoCodigo(): String = (1..6).map { LETRAS.random() }.joinToString("")

fun limparCodigo(texto: String): String =
    texto.uppercase().filter { it in 'A'..'Z' || it in '0'..'9' }.take(6)

object RepositorioListas {

    private val listas get() = Firebase.database.reference.child("listas")

    suspend fun criar(nome: String, abordagem: Abordagem): String {
        RegistoSync.abordagem = abordagem
        val uid = prepararEscrita()
        repeat(5) {
            val codigo = novoCodigo()
            val lista = buildMap {
                put("criadaEm", ServerValue.TIMESTAMP)
                put("membros", mapOf(uid to nome))
                if (abordagem == Abordagem.B) {
                    put("modo", abordagem.name)
                    put("chaveSms", novaChaveSms())
                }
            }
            RegistoSync.evento("ENVIO", "listas/$codigo")
            if (escrever(listas.child(codigo), lista)) return codigo
        }
        throw IllegalStateException("Não foi possível criar a lista")
    }

    suspend fun entrar(nome: String, codigo: String): Abordagem {
        val uid = prepararEscrita()
        RegistoSync.evento("ENVIO", "listas/$codigo/membros/$uid")
        val aceite = escrever(listas.child(codigo).child("membros").child(uid), nome)
        if (!aceite) throw ListaNaoExiste()
        return lerAbordagem(codigo)
    }

    private suspend fun lerAbordagem(codigo: String): Abordagem =
        try {
            val modo = withTimeout(20_000) { listas.child(codigo).child("modo").get().await() }
            if (modo.getValue<String>() == Abordagem.B.name) Abordagem.B else Abordagem.A
        } catch (e: TimeoutCancellationException) {
            throw SemLigacao()
        }

    fun membros(codigo: String): Flow<Set<String>> =
        ouvir(listas.child(codigo).child("membros")) { dados -> dados.children.mapNotNull { it.key }.toSet() }

    fun nomes(codigo: String): Flow<Map<String, String>> =
        ouvir(listas.child(codigo).child("membros")) { dados ->
            dados.children.associate { it.key.orEmpty() to it.getValue<String>().orEmpty() }
        }

    private suspend fun prepararEscrita(): String {
        val uid = try {
            Sessao.garantir()
        } catch (e: FirebaseNetworkException) {
            throw SemLigacao()
        }
        // sem nada para ouvir, a firebase desliga-se ao fim de 1 a 2 minutos. ouvir os produtos mantém-na ligada
        Firebase.database.getReference("produtos").keepSynced(true)
        val ligacao = Firebase.database.getReference(".info/connected")
        val ligado = withTimeoutOrNull(10_000) {
            ouvir(ligacao) { it.getValue<Boolean>() == true }.first { it }
        }
        if (ligado == null) throw SemLigacao()
        return uid
    }

    private suspend fun escrever(sitio: DatabaseReference, valor: Any): Boolean =
        try {
            withTimeout(20_000) { sitio.setValue(valor).await() }
            true
        } catch (e: DatabaseException) {
            false
        } catch (e: TimeoutCancellationException) {
            throw SemLigacao()
        }
}

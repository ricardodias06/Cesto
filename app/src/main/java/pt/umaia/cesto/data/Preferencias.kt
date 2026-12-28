package pt.umaia.cesto.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import pt.umaia.cesto.data.model.Abordagem
import pt.umaia.cesto.data.model.ModoSms

private val Context.dataStore by preferencesDataStore(name = "cesto")

private val NOME = stringPreferencesKey("nome")
private val CODIGO = stringPreferencesKey("codigo")
private val ABORDAGEM = stringPreferencesKey("abordagem")
private val MODO_SMS = stringPreferencesKey("modoSms")
private val NUMERO = stringPreferencesKey("numero")
private val AVISOS_ACEITES = stringSetPreferencesKey("avisosAceites")
private val ORDEM = stringPreferencesKey("ordem")
private val ESCOLHIDAS = stringSetPreferencesKey("categorias")

data class ListaGuardada(val nome: String, val codigo: String, val abordagem: Abordagem = Abordagem.A)

class Preferencias(private val context: Context) {

    val lista: Flow<ListaGuardada?> = context.dataStore.data.map { guardado ->
        val nome = guardado[NOME]
        val codigo = guardado[CODIGO]
        val abordagem = if (guardado[ABORDAGEM] == Abordagem.B.name) Abordagem.B else Abordagem.A
        if (nome != null && codigo != null) ListaGuardada(nome, codigo, abordagem) else null
    }

    val avisosAceites: Flow<Set<String>> = context.dataStore.data.map { it[AVISOS_ACEITES].orEmpty() }

    val modoSms: Flow<ModoSms?> = context.dataStore.data.map { guardado ->
        ModoSms.entries.find { it.name == guardado[MODO_SMS] }
    }

    val numero: Flow<String?> = context.dataStore.data.map { it[NUMERO] }

    // a ordem e as categorias ficam ao sair da lista: são da loja desta pessoa
    val ordem: Flow<List<String>> = context.dataStore.data.map { guardado ->
        comTodas(guardado[ORDEM]?.split("\n").orEmpty())
    }

    val escolhidas: Flow<Map<String, String>> = context.dataStore.data.map { guardado ->
        guardado[ESCOLHIDAS].orEmpty().associate { it.substringBefore("=") to it.substringAfter("=") }
    }

    suspend fun guardarOrdem(ordem: List<String>) {
        context.dataStore.edit { it[ORDEM] = ordem.joinToString("\n") }
    }

    suspend fun guardarCategoria(produtoId: String, categoria: String) {
        context.dataStore.edit { guardado ->
            val outras = guardado[ESCOLHIDAS].orEmpty().filterNot { it.startsWith("$produtoId=") }
            guardado[ESCOLHIDAS] = (outras + "$produtoId=$categoria").toSet()
        }
    }

    suspend fun guardarModoSms(modo: ModoSms) {
        context.dataStore.edit { it[MODO_SMS] = modo.name }
    }

    suspend fun guardarNumero(numero: String) {
        context.dataStore.edit { it[NUMERO] = numero }
    }

    suspend fun aceitarAviso(aviso: String) {
        context.dataStore.edit { guardado ->
            guardado[AVISOS_ACEITES] = guardado[AVISOS_ACEITES].orEmpty() + aviso
        }
    }

    suspend fun guardar(nome: String, codigo: String, abordagem: Abordagem) {
        context.dataStore.edit { guardado ->
            guardado[NOME] = nome
            guardado[CODIGO] = codigo
            guardado[ABORDAGEM] = abordagem.name
        }
    }

    suspend fun esquecer() {
        context.dataStore.edit { guardado ->
            guardado.remove(NOME)
            guardado.remove(CODIGO)
            guardado.remove(ABORDAGEM)
            guardado.remove(AVISOS_ACEITES)
            guardado.remove(MODO_SMS)
        }
    }
}

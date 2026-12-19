package pt.umaia.cesto.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import pt.umaia.cesto.data.model.Abordagem

private val Context.dataStore by preferencesDataStore(name = "cesto")

private val NOME = stringPreferencesKey("nome")
private val CODIGO = stringPreferencesKey("codigo")
private val ABORDAGEM = stringPreferencesKey("abordagem")

data class ListaGuardada(val nome: String, val codigo: String, val abordagem: Abordagem = Abordagem.A)

class Preferencias(private val context: Context) {

    val lista: Flow<ListaGuardada?> = context.dataStore.data.map { guardado ->
        val nome = guardado[NOME]
        val codigo = guardado[CODIGO]
        val abordagem = if (guardado[ABORDAGEM] == Abordagem.B.name) Abordagem.B else Abordagem.A
        if (nome != null && codigo != null) ListaGuardada(nome, codigo, abordagem) else null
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
        }
    }
}

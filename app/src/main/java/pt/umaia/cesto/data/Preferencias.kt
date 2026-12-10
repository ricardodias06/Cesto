package pt.umaia.cesto.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "cesto")

private val NOME = stringPreferencesKey("nome")
private val CODIGO = stringPreferencesKey("codigo")

data class ListaGuardada(val nome: String, val codigo: String)

class Preferencias(private val context: Context) {

    val lista: Flow<ListaGuardada?> = context.dataStore.data.map { guardado ->
        val nome = guardado[NOME]
        val codigo = guardado[CODIGO]
        if (nome != null && codigo != null) ListaGuardada(nome, codigo) else null
    }

    suspend fun guardar(nome: String, codigo: String) {
        context.dataStore.edit { guardado ->
            guardado[NOME] = nome
            guardado[CODIGO] = codigo
        }
    }

    suspend fun esquecer() {
        context.dataStore.edit { guardado ->
            guardado.remove(NOME)
            guardado.remove(CODIGO)
        }
    }
}

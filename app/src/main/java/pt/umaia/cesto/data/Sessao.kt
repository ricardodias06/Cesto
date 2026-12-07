package pt.umaia.cesto.data

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.tasks.await

object Sessao {

    suspend fun garantir(): String {
        val auth = Firebase.auth
        val utilizador = auth.currentUser ?: auth.signInAnonymously().await().user
        return checkNotNull(utilizador).uid
    }
}

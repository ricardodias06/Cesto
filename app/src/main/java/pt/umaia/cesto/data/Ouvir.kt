package pt.umaia.cesto.data

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

fun <T> ouvir(sitio: DatabaseReference, ler: (DataSnapshot) -> T): Flow<T> = callbackFlow {
    Sessao.garantir()
    val ouvinte = object : ValueEventListener {
        override fun onDataChange(dados: DataSnapshot) {
            trySend(ler(dados))
        }

        override fun onCancelled(erro: DatabaseError) {
            close(erro.toException())
        }
    }
    sitio.addValueEventListener(ouvinte)
    awaitClose { sitio.removeEventListener(ouvinte) }
}

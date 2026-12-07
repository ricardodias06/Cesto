package pt.umaia.cesto.data

import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseException
import com.google.firebase.database.database
import com.google.firebase.database.getValue
import kotlinx.coroutines.flow.Flow
import pt.umaia.cesto.data.model.Produto

object RepositorioProdutos {

    private val produtos get() = Firebase.database.reference.child("produtos")

    fun todos(): Flow<List<Produto>> =
        ouvir(produtos) { dados -> dados.children.mapNotNull { lerProduto(it) } }

    fun um(id: String): Flow<Produto?> =
        ouvir(produtos.child(id)) { dados -> lerProduto(dados) }

    private fun lerProduto(dados: DataSnapshot): Produto? =
        try {
            dados.getValue<Produto>()?.copy(id = dados.key.orEmpty())
        } catch (e: DatabaseException) {
            null
        }
}

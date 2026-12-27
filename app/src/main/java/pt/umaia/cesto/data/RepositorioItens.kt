package pt.umaia.cesto.data

import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseException
import com.google.firebase.database.database
import com.google.firebase.database.getValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.retryWhen
import pt.umaia.cesto.data.model.ItemLista
import pt.umaia.cesto.data.model.Produto

object RepositorioItens {

    private fun itens(codigo: String) =
        Firebase.database.reference.child("listas").child(codigo).child("itens")

    suspend fun manterCopia(codigo: String, dao: ItensDao) {
        val vistos = mutableMapOf<String, ItemLista>()
        ouvir(itens(codigo)) { dados -> dados.children.mapNotNull { lerItem(codigo, it) } }
            .retryWhen { _, _ ->
                delay(5_000)
                true
            }
            .collect { lista ->
                val agora = lista.associateBy { it.produtoId }
                for (id in agora.keys + vistos.keys) {
                    if (agora[id] != vistos[id]) RegistoSync.evento("RECECAO", "listas/$codigo/itens/$id")
                }
                vistos.clear()
                vistos.putAll(agora)
                dao.substituir(codigo, lista)
            }
    }

    suspend fun adicionar(codigo: String, produto: Produto, quantidade: Int, dao: ItensDao) {
        val jaTinha = dao.um(codigo, produto.id)?.quantidade ?: 0
        escrever(
            codigo, produto.id, mapOf(
                "nome" to produto.nome,
                "emoji" to produto.emoji,
                "preco" to produto.preco,
                "quantidade" to minOf(99, jaTinha + quantidade),
                "apanhadoPor" to null,
                "apanhadoNome" to null,
            )
        )
    }

    fun marcar(codigo: String, item: ItemLista, uid: String, nome: String) {
        escrever(codigo, item.produtoId, mapOf("apanhadoPor" to uid, "apanhadoNome" to nome))
    }

    fun desmarcar(codigo: String, item: ItemLista) {
        escrever(codigo, item.produtoId, mapOf("apanhadoPor" to null, "apanhadoNome" to null))
    }

    fun remover(codigo: String, item: ItemLista) {
        RegistoSync.evento("ENVIO", "listas/$codigo/itens/${item.produtoId}")
        itens(codigo).child(item.produtoId).removeValue()
    }

    private fun escrever(codigo: String, produtoId: String, valores: Map<String, Any?>) {
        RegistoSync.evento("ENVIO", "listas/$codigo/itens/$produtoId")
        itens(codigo).child(produtoId).updateChildren(valores)
    }

    private fun lerItem(codigo: String, dados: DataSnapshot): ItemLista? =
        try {
            ItemLista(
                codigo = codigo,
                produtoId = dados.key ?: return null,
                nome = dados.child("nome").getValue<String>() ?: return null,
                emoji = dados.child("emoji").getValue<String>() ?: "🛒",
                preco = dados.child("preco").getValue<Double>() ?: return null,
                quantidade = dados.child("quantidade").getValue<Int>() ?: return null,
                apanhadoPor = dados.child("apanhadoPor").getValue<String>(),
                apanhadoNome = dados.child("apanhadoNome").getValue<String>(),
            )
        } catch (e: DatabaseException) {
            null
        }
}

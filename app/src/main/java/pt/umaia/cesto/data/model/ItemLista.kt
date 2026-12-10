package pt.umaia.cesto.data.model

import androidx.room.Entity

@Entity(tableName = "itens", primaryKeys = ["codigo", "produtoId"])
data class ItemLista(
    val codigo: String,
    val produtoId: String,
    val nome: String,
    val emoji: String,
    val preco: Double,
    val quantidade: Int,
    val apanhadoPor: String? = null,
    val apanhadoNome: String? = null,
) {
    val subtotal: Double
        get() = preco * quantidade

    val apanhado: Boolean
        get() = apanhadoPor != null
}

package pt.umaia.cesto.data.model

data class Produto(
    val id: String = "",
    val nome: String = "",
    val preco: Double = 0.0,
    val categoria: String = "",
    val descricao: String = "",
    val emoji: String = "🛒",
    val emPromocao: Boolean = false,
)
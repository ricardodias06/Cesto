package pt.umaia.cesto.data.model

enum class Gesto { JUNTOU, APANHOU, DESMARCOU, REMOVEU, REPOS }

// quem é null quando fui eu
data class Passo(
    val id: String,
    val gesto: Gesto,
    val quem: String?,
    val hora: Long,
    val nome: String,
    val quantidade: Int,
)

data class Fora(
    val produtoId: String,
    val nome: String,
    val emoji: String,
    val preco: Double,
    val quantidade: Int,
    val quem: String?,
    val hora: Long,
    val vistos: List<String>,
)

data class Historico(val fora: List<Fora> = emptyList(), val passos: List<Passo> = emptyList())

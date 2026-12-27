package pt.umaia.cesto.data.model

enum class Gesto { JUNTOU, APANHOU, DESMARCOU, REMOVEU, REPOS, MUDOU }

// quem é null quando fui eu
data class Passo(
    val id: String,
    val gesto: Gesto,
    val quem: String?,
    val hora: Long,
    val nome: String,
    val quantidade: Int,
    val depois: Depois? = null,
)

// null no que ficou igual
data class Depois(val quantidade: Int?, val nome: String?, val preco: Double?)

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

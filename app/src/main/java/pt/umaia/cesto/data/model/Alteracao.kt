package pt.umaia.cesto.data.model

enum class TipoAlteracao { ADICIONAR, MARCAR, DESMARCAR, REMOVER }

data class Alteracao(
    val id: String,
    val codigo: String,
    val produtoId: String,
    val tipo: TipoAlteracao,
    val autor: String,
    val autorNome: String,
    val hora: Long,
    val nome: String = "",
    val emoji: String = "",
    val preco: Double = 0.0,
    val quantidade: Int = 0,
    val vistos: List<String> = emptyList(),
)

data class ItemJunto(
    val produtoId: String,
    val nome: String,
    val emoji: String,
    val preco: Double,
    val quantidade: Int,
    val noCarrinho: Map<String, String>,
    val apanhados: Int,
    val adicoes: List<String>,
    val marcacoes: List<String>,
) {
    val apanhado: Boolean
        get() = apanhados >= quantidade

    val aDobrar: Boolean
        get() = apanhado && noCarrinho.size >= 2
}

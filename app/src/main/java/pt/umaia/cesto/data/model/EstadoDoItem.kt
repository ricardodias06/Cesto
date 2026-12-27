package pt.umaia.cesto.data.model

enum class Entrega { SO_AQUI, SMS_ENVIADO, NO_SERVIDOR, NO_OUTRO, NO_OUTRO_POR_SMS, VEIO_POR_SMS }

data class EstadoDoItem(
    val entrega: Entrega?,
    val marcacoes: List<String>,
    val euTenho: Boolean,
    val outros: List<String>,
    val faltam: Int = 0,
) {
    val carrinhos: Int
        get() = outros.size + if (euTenho) 1 else 0

    val aDobrar: Boolean
        get() = carrinhos >= 2 && faltam == 0

    val aviso: String?
        get() = if (aDobrar && euTenho) marcacoes.sorted().joinToString("-") else null
}

data class ListaB(val itens: List<ItemLista>, val estados: Map<String, EstadoDoItem>)

package pt.umaia.cesto.ui.lista

import pt.umaia.cesto.data.model.Entrega

fun textoDaEntrega(entrega: Entrega, membros: List<String>): String = when (entrega) {
    Entrega.SO_AQUI -> "Só no teu telemóvel"
    Entrega.SMS_ENVIADO -> "Enviado por SMS"
    Entrega.NO_OUTRO_POR_SMS -> "Já chegou por SMS"
    Entrega.VEIO_POR_SMS -> "Veio por SMS"
    Entrega.NO_SERVIDOR -> "Chegou ao servidor"
    Entrega.NO_OUTRO -> membros.singleOrNull()?.let { "Já chegou à $it" } ?: "Já chegou a outra pessoa"
}

fun mensagemADobrar(outros: List<String>): String {
    val pessoas = listOf("Tu") + outros.map { "a $it" }
    val quem = pessoas.dropLast(1).joinToString(", ") + " e " + pessoas.last()
    val marcacoes = if (pessoas.size == 2) "as duas marcações" else "as marcações"
    return "$quem puseram este produto no carrinho sem rede. A app juntou $marcacoes para não se perder nenhuma."
}

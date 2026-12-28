package pt.umaia.cesto.ui.lista

import pt.umaia.cesto.data.model.Entrega
import pt.umaia.cesto.data.model.ItemLista

fun textoDaLigacao(estado: ListaEstado): String? = when {
    estado.online == null -> null
    estado.online -> "Online"
    estado.smsPronto -> "Sem dados, por SMS"
    else -> "Sem internet"
}

fun textoDoGrupo(grupo: GrupoDaLista): String? = when (grupo.faltam) {
    null -> null
    0 -> "tudo no carrinho"
    1 -> "falta 1"
    else -> "faltam ${grupo.faltam}"
}

fun textoDoResumo(estado: ListaEstado): String = when {
    estado.itens.isEmpty() -> "Sem produtos"
    estado.semPreco == 0 -> "${estado.noCarrinho} de ${estado.itens.size} no carrinho"
    else -> "${estado.noCarrinho} de ${estado.itens.size} no carrinho, ${estado.semPreco} sem preço"
}

fun textoDoCarrinho(item: ItemLista, meu: Boolean, carrinhos: Int, faltam: Int = 0): String? = when {
    faltam == 1 -> "Falta 1, o resto já está no carrinho"
    faltam > 1 -> "Faltam $faltam, o resto já está no carrinho"
    !item.apanhado -> null
    carrinhos == 2 -> "Nos dois carrinhos"
    carrinhos > 2 -> "Em $carrinhos carrinhos"
    meu -> "No teu carrinho"
    else -> "No carrinho da ${item.apanhadoNome.orEmpty()}"
}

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

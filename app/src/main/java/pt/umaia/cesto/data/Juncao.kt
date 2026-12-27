package pt.umaia.cesto.data

import pt.umaia.cesto.data.model.Alteracao
import pt.umaia.cesto.data.model.ItemJunto
import pt.umaia.cesto.data.model.TipoAlteracao

private val maisRecente = compareBy<Alteracao>({ it.hora }, { it.id })

fun juntar(alteracoes: Collection<Alteracao>): List<ItemJunto> {
    val unicas = alteracoes.distinctBy { it.id }
    val porId = unicas.associateBy { it.id }

    val anuladas = mutableSetOf<String>()
    for (alteracao in unicas) {
        for (id in alteracao.vistos) {
            val alvo = porId[id] ?: continue
            if (alvo.produtoId == alteracao.produtoId && anula(alteracao.tipo, alvo.tipo)) {
                anuladas.add(id)
            }
        }
    }

    return unicas
        .filter { it.id !in anuladas }
        .groupBy { it.produtoId }
        .mapNotNull { (produtoId, vivas) -> item(produtoId, vivas) }
        .sortedBy { it.produtoId }
}

private fun anula(quem: TipoAlteracao, alvo: TipoAlteracao): Boolean = when (quem) {
    TipoAlteracao.DESMARCAR -> alvo == TipoAlteracao.MARCAR
    TipoAlteracao.REMOVER -> alvo == TipoAlteracao.ADICIONAR || alvo == TipoAlteracao.MARCAR
    else -> false
}

private fun item(produtoId: String, vivas: List<Alteracao>): ItemJunto? {
    val adicoes = vivas.filter { it.tipo == TipoAlteracao.ADICIONAR }.sortedWith(maisRecente)
    val marcacoes = vivas.filter { it.tipo == TipoAlteracao.MARCAR }.sortedWith(maisRecente)
    if (adicoes.isEmpty() && marcacoes.isEmpty()) return null

    // cada marcação sabe quantos a pessoa viu; se entretanto pediram mais, ainda faltam
    val apanhados = marcacoes.maxOfOrNull { it.quantidade } ?: 0
    val quantidade = if (adicoes.isNotEmpty()) adicoes.sumOf { it.quantidade } else apanhados
    val dados = (adicoes + marcacoes).maxWith(maisRecente)

    return ItemJunto(
        produtoId = produtoId,
        nome = dados.nome,
        emoji = dados.emoji,
        preco = dados.preco,
        quantidade = quantidade.coerceIn(1, 99),
        apanhados = apanhados,
        noCarrinho = marcacoes.associate { it.autor to it.autorNome }.toSortedMap(),
        adicoes = adicoes.map { it.id },
        marcacoes = marcacoes.map { it.id },
    )
}

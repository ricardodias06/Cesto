package pt.umaia.cesto.data

import pt.umaia.cesto.data.model.Alteracao
import pt.umaia.cesto.data.model.ItemJunto
import pt.umaia.cesto.data.model.TipoAlteracao

internal val maisRecente = compareBy<Alteracao>({ it.hora }, { it.id })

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
        .mapNotNull { (produtoId, vivas) -> item(produtoId, vivas, porId) }
        .sortedBy { it.produtoId }
}

// quem muda ou repõe diz em vistos de onde partiu: com a mesma origem fica a maior, as outras somam
internal fun somar(adicoes: List<Alteracao>, porId: Map<String, Alteracao>): Int {
    var grupos = emptyList<Pair<Set<String>, Int>>()
    for (adicao in adicoes) {
        val origem = origem(adicao, porId)
        val (iguais, outros) = grupos.partition { (ids, _) -> ids.any { it in origem } }
        val ids = iguais.fold(origem) { juntas, (delas, _) -> juntas + delas }
        val maior = maxOf(adicao.quantidade, iguais.maxOfOrNull { it.second } ?: 0)
        grupos = outros + (ids to maior)
    }
    return grupos.sumOf { it.second }
}

private fun origem(adicao: Alteracao, porId: Map<String, Alteracao>): Set<String> {
    val ids = mutableSetOf<String>()
    val porVer = ArrayDeque(listOf(adicao.id))
    while (porVer.isNotEmpty()) {
        val id = porVer.removeFirst()
        if (ids.add(id)) porVer += porId[id]?.vistos.orEmpty()
    }
    return ids
}

// no nome e no preço ganha a última vez que alguém os mudou; mexer só na quantidade não conta
internal fun dados(adicoes: List<Alteracao>, porId: Map<String, Alteracao>): Alteracao {
    val ultima = adicoes.maxWith(maisRecente)
    val historia = adicoes.flatMap { origem(it, porId) }.distinct().mapNotNull { porId[it] }
        .filter { it.tipo == TipoAlteracao.ADICIONAR }
    fun <T> campo(valor: (Alteracao) -> T): T {
        val mudancas = historia.filter { nova ->
            val antes = nova.vistos.mapNotNull { porId[it] }.filter { it.tipo == TipoAlteracao.ADICIONAR }
            antes.isNotEmpty() && antes.none { valor(it) == valor(nova) }
        }
        return valor(mudancas.maxWithOrNull(maisRecente) ?: ultima)
    }
    return ultima.copy(nome = campo { it.nome }, preco = campo { it.preco })
}

private fun anula(quem: TipoAlteracao, alvo: TipoAlteracao): Boolean = when (quem) {
    TipoAlteracao.DESMARCAR -> alvo == TipoAlteracao.MARCAR
    TipoAlteracao.REMOVER -> alvo == TipoAlteracao.ADICIONAR || alvo == TipoAlteracao.MARCAR
    else -> false
}

private fun item(produtoId: String, vivas: List<Alteracao>, porId: Map<String, Alteracao>): ItemJunto? {
    val adicoes = vivas.filter { it.tipo == TipoAlteracao.ADICIONAR }.sortedWith(maisRecente)
    val marcacoes = vivas.filter { it.tipo == TipoAlteracao.MARCAR }.sortedWith(maisRecente)
    if (adicoes.isEmpty() && marcacoes.isEmpty()) return null

    // cada marcação sabe quantos a pessoa viu; se entretanto pediram mais, ainda faltam
    val apanhados = marcacoes.maxOfOrNull { it.quantidade } ?: 0
    val quantidade = if (adicoes.isNotEmpty()) somar(adicoes, porId) else apanhados
    val dados = dados(adicoes.ifEmpty { marcacoes }, porId)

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

package pt.umaia.cesto.data

import pt.umaia.cesto.data.model.Alteracao
import pt.umaia.cesto.data.model.Depois
import pt.umaia.cesto.data.model.Fora
import pt.umaia.cesto.data.model.Gesto
import pt.umaia.cesto.data.model.Historico
import pt.umaia.cesto.data.model.ItemJunto
import pt.umaia.cesto.data.model.Passo
import pt.umaia.cesto.data.model.TipoAlteracao

fun verHistorico(alteracoes: List<Alteracao>, uid: String): Historico {
    val unicas = alteracoes.distinctBy { it.id }.sortedWith(maisRecente).reversed()
    val porId = unicas.associateBy { it.id }
    val naLista = juntar(unicas).map { it.produtoId }.toSet()
    val mudancas = mudancas(unicas)

    return Historico(
        fora = unicas
            .filter { it.tipo == TipoAlteracao.REMOVER && it.id !in mudancas && it.produtoId !in naLista }
            .mapNotNull { fora(it, porId, uid) }
            .distinctBy { it.produtoId },
        passos = unicas.mapNotNull { passo(it, porId, mudancas, uid) },
    )
}

// mudar é juntar o novo e tirar o antigo, à mesma hora: as duas têm os mesmos vistos
fun mudanca(
    item: ItemJunto, novoNome: String, novoPreco: Double, quantidade: Int,
    codigo: String, uid: String, nome: String, ids: List<String>, hora: Long,
): List<Alteracao> {
    val novo = Alteracao(
        id = ids[0], codigo = codigo, produtoId = item.produtoId, tipo = TipoAlteracao.ADICIONAR,
        autor = uid, autorNome = nome, hora = hora,
        nome = novoNome, emoji = item.emoji, preco = novoPreco, quantidade = quantidade,
        vistos = item.adicoes.ifEmpty { item.marcacoes },
    )
    if (item.adicoes.isEmpty()) return listOf(novo)
    val antigo = Alteracao(
        id = ids[1], codigo = codigo, produtoId = item.produtoId, tipo = TipoAlteracao.REMOVER,
        autor = uid, autorNome = nome, hora = hora, vistos = item.adicoes,
    )
    return listOf(novo, antigo)
}

// os ids das alterações que são metade de uma mudança
fun mudancas(alteracoes: List<Alteracao>): Set<String> =
    alteracoes.filter { it.vistos.isNotEmpty() }
        .groupBy { listOf(it.produtoId, it.autor, it.hora) }
        .values.filter { it.size == 2 && it.map(Alteracao::tipo).toSet() == METADES }
        .flatten().map { it.id }.toSet()

private val METADES = setOf(TipoAlteracao.ADICIONAR, TipoAlteracao.REMOVER)

// vistos diz o que se está a repor, para a junção contar uma só vez se os dois repuserem
fun reposicao(fora: Fora, codigo: String, uid: String, nome: String, id: String, hora: Long) =
    Alteracao(
        id = id, codigo = codigo, produtoId = fora.produtoId, tipo = TipoAlteracao.ADICIONAR,
        autor = uid, autorNome = nome, hora = hora,
        nome = fora.nome, emoji = fora.emoji, preco = fora.preco, quantidade = fora.quantidade,
        vistos = fora.vistos,
    )

private fun passo(
    alteracao: Alteracao, porId: Map<String, Alteracao>, mudancas: Set<String>, uid: String,
): Passo? {
    if (alteracao.id in mudancas) return passoDaMudanca(alteracao, porId, uid)
    val gesto = when (alteracao.tipo) {
        TipoAlteracao.ADICIONAR -> if (alteracao.vistos.isEmpty()) Gesto.JUNTOU else Gesto.REPOS
        TipoAlteracao.MARCAR -> Gesto.APANHOU
        TipoAlteracao.DESMARCAR -> Gesto.DESMARCOU
        TipoAlteracao.REMOVER -> Gesto.REMOVEU
    }
    val alvos = alvos(alteracao, porId).ifEmpty { return null }
    return Passo(
        id = alteracao.id, gesto = gesto, quem = quem(alteracao, uid), hora = alteracao.hora,
        nome = dados(alvos, porId).nome, quantidade = quantos(alvos, porId),
    )
}

private fun passoDaMudanca(nova: Alteracao, porId: Map<String, Alteracao>, uid: String): Passo? {
    if (nova.tipo == TipoAlteracao.REMOVER) return null
    val alvos = vistas(nova, porId).ifEmpty { return null }
    val antes = dados(alvos, porId)
    val quantidade = quantos(alvos, porId)
    return Passo(
        id = nova.id, gesto = Gesto.MUDOU, quem = quem(nova, uid), hora = nova.hora,
        nome = antes.nome, quantidade = quantidade,
        depois = Depois(
            quantidade = nova.quantidade.takeIf { it != quantidade },
            nome = nova.nome.takeIf { it != antes.nome },
            preco = nova.preco.takeIf { it != antes.preco },
        ),
    )
}

private fun fora(remocao: Alteracao, porId: Map<String, Alteracao>, uid: String): Fora? {
    val alvos = alvos(remocao, porId).ifEmpty { return null }
    val dados = dados(alvos, porId)
    return Fora(
        produtoId = remocao.produtoId, nome = dados.nome, emoji = dados.emoji, preco = dados.preco,
        quantidade = quantos(alvos, porId), quem = quem(remocao, uid), hora = remocao.hora,
        vistos = alvos.map { it.id }.sorted(),
    )
}

// remover e desmarcar não levam o nome do produto: vai-se buscar ao que anularam
private fun alvos(alteracao: Alteracao, porId: Map<String, Alteracao>): List<Alteracao> {
    if (alteracao.tipo == TipoAlteracao.ADICIONAR || alteracao.tipo == TipoAlteracao.MARCAR) return listOf(alteracao)
    return vistas(alteracao, porId)
}

private fun vistas(alteracao: Alteracao, porId: Map<String, Alteracao>): List<Alteracao> {
    val vistas = alteracao.vistos.mapNotNull { porId[it] }
        .filter { it.produtoId == alteracao.produtoId }
        .sortedWith(maisRecente)
    return vistas.filter { it.tipo == TipoAlteracao.ADICIONAR }
        .ifEmpty { vistas.filter { it.tipo == TipoAlteracao.MARCAR } }
}

private fun quantos(alvos: List<Alteracao>, porId: Map<String, Alteracao>): Int {
    val total = if (alvos.first().tipo == TipoAlteracao.ADICIONAR) somar(alvos, porId) else alvos.maxOf { it.quantidade }
    return total.coerceIn(1, 99)
}

private fun quem(alteracao: Alteracao, uid: String): String? = alteracao.autorNome.takeIf { alteracao.autor != uid }

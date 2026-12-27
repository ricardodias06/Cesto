package pt.umaia.cesto.data

import pt.umaia.cesto.data.model.Alteracao
import pt.umaia.cesto.data.model.Fora
import pt.umaia.cesto.data.model.Gesto
import pt.umaia.cesto.data.model.Historico
import pt.umaia.cesto.data.model.Passo
import pt.umaia.cesto.data.model.TipoAlteracao

fun verHistorico(alteracoes: List<Alteracao>, uid: String): Historico {
    val unicas = alteracoes.distinctBy { it.id }.sortedWith(maisRecente).reversed()
    val porId = unicas.associateBy { it.id }
    val naLista = juntar(unicas).map { it.produtoId }.toSet()

    return Historico(
        fora = unicas
            .filter { it.tipo == TipoAlteracao.REMOVER && it.produtoId !in naLista }
            .mapNotNull { fora(it, porId, uid) }
            .distinctBy { it.produtoId },
        passos = unicas.mapNotNull { passo(it, porId, uid) },
    )
}

// vistos diz o que se está a repor, para a junção contar uma só vez se os dois repuserem
fun reposicao(fora: Fora, codigo: String, uid: String, nome: String, id: String, hora: Long) =
    Alteracao(
        id = id, codigo = codigo, produtoId = fora.produtoId, tipo = TipoAlteracao.ADICIONAR,
        autor = uid, autorNome = nome, hora = hora,
        nome = fora.nome, emoji = fora.emoji, preco = fora.preco, quantidade = fora.quantidade,
        vistos = fora.vistos,
    )

private fun passo(alteracao: Alteracao, porId: Map<String, Alteracao>, uid: String): Passo? {
    val gesto = when (alteracao.tipo) {
        TipoAlteracao.ADICIONAR -> if (alteracao.vistos.isEmpty()) Gesto.JUNTOU else Gesto.REPOS
        TipoAlteracao.MARCAR -> Gesto.APANHOU
        TipoAlteracao.DESMARCAR -> Gesto.DESMARCOU
        TipoAlteracao.REMOVER -> Gesto.REMOVEU
    }
    val alvos = alvos(alteracao, porId).ifEmpty { return null }
    return Passo(
        id = alteracao.id, gesto = gesto, quem = quem(alteracao, uid), hora = alteracao.hora,
        nome = alvos.last().nome, quantidade = quantos(alvos),
    )
}

private fun fora(remocao: Alteracao, porId: Map<String, Alteracao>, uid: String): Fora? {
    val alvos = alvos(remocao, porId).ifEmpty { return null }
    val dados = alvos.last()
    return Fora(
        produtoId = remocao.produtoId, nome = dados.nome, emoji = dados.emoji, preco = dados.preco,
        quantidade = quantos(alvos), quem = quem(remocao, uid), hora = remocao.hora,
        vistos = alvos.map { it.id }.sorted(),
    )
}

// remover e desmarcar não levam o nome do produto: vai-se buscar ao que anularam
private fun alvos(alteracao: Alteracao, porId: Map<String, Alteracao>): List<Alteracao> {
    if (alteracao.tipo == TipoAlteracao.ADICIONAR || alteracao.tipo == TipoAlteracao.MARCAR) return listOf(alteracao)
    val vistas = alteracao.vistos.mapNotNull { porId[it] }
        .filter { it.produtoId == alteracao.produtoId }
        .sortedWith(maisRecente)
    return vistas.filter { it.tipo == TipoAlteracao.ADICIONAR }
        .ifEmpty { vistas.filter { it.tipo == TipoAlteracao.MARCAR } }
}

private fun quantos(alvos: List<Alteracao>): Int {
    val total = if (alvos.first().tipo == TipoAlteracao.ADICIONAR) somar(alvos) else alvos.maxOf { it.quantidade }
    return total.coerceIn(1, 99)
}

private fun quem(alteracao: Alteracao, uid: String): String? = alteracao.autorNome.takeIf { alteracao.autor != uid }

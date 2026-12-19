package pt.umaia.cesto.data

import pt.umaia.cesto.data.model.Alteracao
import pt.umaia.cesto.data.model.ItemJunto
import pt.umaia.cesto.data.model.ItemLista
import pt.umaia.cesto.data.model.TipoAlteracao

data class Leitura(val recibosEmFalta: List<String>, val vistasPeloOutro: List<String>)

fun novoId(): String = (1..8).map { LETRAS.random() }.joinToString("")

fun marcacao(item: ItemJunto, codigo: String, uid: String, nome: String, id: String, hora: Long) =
    Alteracao(
        id = id, codigo = codigo, produtoId = item.produtoId, tipo = TipoAlteracao.MARCAR,
        autor = uid, autorNome = nome, hora = hora,
        nome = item.nome, emoji = item.emoji, preco = item.preco, quantidade = item.quantidade,
    )

fun desmarcacao(
    item: ItemJunto, alteracoes: List<Alteracao>,
    codigo: String, uid: String, nome: String, id: String, hora: Long,
): Alteracao {
    val minhas = alteracoes.filter { it.autor == uid }.map { it.id }.toSet()
    return Alteracao(
        id = id, codigo = codigo, produtoId = item.produtoId, tipo = TipoAlteracao.DESMARCAR,
        autor = uid, autorNome = nome, hora = hora,
        vistos = item.marcacoes.filter { it in minhas }.ifEmpty { item.marcacoes },
    )
}

fun remocao(item: ItemJunto, codigo: String, uid: String, nome: String, id: String, hora: Long) =
    Alteracao(
        id = id, codigo = codigo, produtoId = item.produtoId, tipo = TipoAlteracao.REMOVER,
        autor = uid, autorNome = nome, hora = hora,
        vistos = item.adicoes + item.marcacoes,
    )

fun paraFirebase(alteracao: Alteracao): Map<String, Any> = buildMap {
    put("produtoId", alteracao.produtoId)
    put("tipo", alteracao.tipo.name)
    put("autor", alteracao.autor)
    put("autorNome", alteracao.autorNome)
    put("hora", alteracao.hora)
    if (alteracao.nome.isNotEmpty()) {
        put("nome", alteracao.nome)
        put("emoji", alteracao.emoji)
        put("preco", alteracao.preco)
        put("quantidade", alteracao.quantidade)
    }
    if (alteracao.vistos.isNotEmpty()) put("vistos", alteracao.vistos.associateWith { true })
}

fun daFirebase(codigo: String, id: String, campos: Map<*, *>): Alteracao? {
    return Alteracao(
        id = id,
        codigo = codigo,
        produtoId = campos["produtoId"] as? String ?: return null,
        tipo = TipoAlteracao.entries.find { it.name == campos["tipo"] } ?: return null,
        autor = campos["autor"] as? String ?: return null,
        autorNome = campos["autorNome"] as? String ?: return null,
        hora = (campos["hora"] as? Number)?.toLong() ?: return null,
        nome = campos["nome"] as? String ?: "",
        emoji = campos["emoji"] as? String ?: "",
        preco = (campos["preco"] as? Number)?.toDouble() ?: 0.0,
        quantidade = (campos["quantidade"] as? Number)?.toInt() ?: 0,
        vistos = (campos["vistos"] as? Map<*, *>)?.keys?.map { it.toString() }?.sorted() ?: emptyList(),
    )
}

fun lerServidor(uid: String, alteracoes: List<Alteracao>, recebidas: Map<String, Set<String>>): Leitura {
    val (minhas, dosOutros) = alteracoes.partition { it.autor == uid }
    return Leitura(
        recibosEmFalta = dosOutros.map { it.id }.filter { uid !in recebidas[it].orEmpty() },
        vistasPeloOutro = minhas.map { it.id }.filter { (recebidas[it].orEmpty() - uid).isNotEmpty() },
    )
}

fun paraEcra(item: ItemJunto, codigo: String, uid: String): ItemLista {
    val quem = if (uid in item.noCarrinho) uid else item.noCarrinho.keys.firstOrNull()
    return ItemLista(
        codigo = codigo, produtoId = item.produtoId, nome = item.nome, emoji = item.emoji,
        preco = item.preco, quantidade = item.quantidade,
        apanhadoPor = quem, apanhadoNome = quem?.let { item.noCarrinho[it] },
    )
}

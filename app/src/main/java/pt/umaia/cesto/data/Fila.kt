package pt.umaia.cesto.data

import pt.umaia.cesto.data.model.Alteracao
import pt.umaia.cesto.data.model.Chegada
import pt.umaia.cesto.data.model.Entrega
import pt.umaia.cesto.data.model.EstadoDoItem
import pt.umaia.cesto.data.model.ItemJunto
import pt.umaia.cesto.data.model.ItemLista
import pt.umaia.cesto.data.model.ListaB
import pt.umaia.cesto.data.model.NaFila
import pt.umaia.cesto.data.model.Sms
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
    val quem = when {
        !item.apanhado -> null
        uid in item.noCarrinho -> uid
        else -> item.noCarrinho.keys.first()
    }
    return ItemLista(
        codigo = codigo, produtoId = item.produtoId, nome = item.nome, emoji = item.emoji,
        preco = item.preco, quantidade = item.quantidade,
        apanhadoPor = quem, apanhadoNome = quem?.let { item.noCarrinho[it] },
    )
}

fun verLista(fila: List<NaFila>, codigo: String, uid: String): ListaB {
    val juntos = juntar(fila.map { it.alteracao })
    val porProduto = fila.groupBy { it.alteracao.produtoId }
    return ListaB(
        itens = juntos.map { paraEcra(it, codigo, uid) },
        estados = juntos.associate { it.produtoId to estado(it, porProduto[it.produtoId].orEmpty(), uid) },
    )
}

private val ultimaNaFila = compareBy<NaFila>({ it.alteracao.hora }, { it.ordem })

private fun estado(item: ItemJunto, linhas: List<NaFila>, uid: String): EstadoDoItem {
    val euTenho = uid in item.noCarrinho
    val outros = (item.noCarrinho - uid).values.toList()
    val minha = linhas.filter { it.alteracao.autor == uid }.maxWithOrNull(ultimaNaFila)
    val soNoMeuCarrinho = item.apanhado && euTenho && outros.isEmpty()
    return EstadoDoItem(
        entrega = when {
            minha != null && minha.chegada != Chegada.NO_OUTRO && minha.sms != Sms.CHEGOU -> aCaminho(minha)
            linhas.maxWithOrNull(ultimaNaFila)?.veioPorSms(uid) == true -> Entrega.VEIO_POR_SMS
            minha == null || (minha.chegada == Chegada.NO_OUTRO && !soNoMeuCarrinho) -> null
            minha.sms == Sms.CHEGOU -> Entrega.NO_OUTRO_POR_SMS
            else -> Entrega.NO_OUTRO
        },
        marcacoes = item.marcacoes,
        euTenho = euTenho,
        outros = outros,
        faltam = if (item.noCarrinho.isEmpty()) 0 else (item.quantidade - item.apanhados).coerceAtLeast(0),
    )
}

private fun aCaminho(minha: NaFila): Entrega = when {
    minha.chegada == Chegada.NO_SERVIDOR -> Entrega.NO_SERVIDOR
    minha.sms == Sms.ENVIADO -> Entrega.SMS_ENVIADO
    else -> Entrega.SO_AQUI
}

private fun NaFila.veioPorSms(uid: String): Boolean = alteracao.autor != uid && sms == Sms.CHEGOU

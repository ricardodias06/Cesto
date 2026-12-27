package pt.umaia.cesto.data

import pt.umaia.cesto.data.model.Alteracao
import pt.umaia.cesto.data.model.Membro
import pt.umaia.cesto.data.model.Produto
import pt.umaia.cesto.data.model.TipoAlteracao
import java.net.URLDecoder
import java.net.URLEncoder
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import kotlin.math.roundToInt

private const val MAXIMO = 140
private const val LETRAS_DO_AUTOR = 6
private const val LETRAS_DA_ASSINATURA = 12

private val MENSAGEM = Regex("(Cesto ([A-Z0-9]{6}) ([A-Za-z0-9]{6}) ([AR])([A-Za-z0-9,.*_+%-]+)) ([A-Z2-9]{12})\n.{11}")
private val ALTERACAO = Regex(
    "([A-Z2-9]{8})([AMDR])([0-9]{2}|x[A-Z2-9]{6})([0-9]{2})([0-9a-z]{8})((?:[A-Z2-9]{8})*)" +
        "(?:[.]([0-9]{1,6})(?:[.]([A-Za-z0-9.*_+%-]+))?)?"
)
private val ID = Regex("[A-Z2-9]{8}")

private val LETRA = mapOf(
    TipoAlteracao.ADICIONAR to "A",
    TipoAlteracao.MARCAR to "M",
    TipoAlteracao.DESMARCAR to "D",
    TipoAlteracao.REMOVER to "R",
)

data class SmsLido(val autor: String, val alteracoes: List<Alteracao>, val recibos: List<String>)

data class SmsPronto(val texto: String, val ids: List<String>)

fun novaChaveSms(): String {
    val sorte = SecureRandom()
    return (1..32).map { LETRAS[sorte.nextInt(LETRAS.length)] }.joinToString("")
}

fun cabeNumSms(alteracao: Alteracao): Boolean =
    tamanho(listOf(paraSms(alteracao, emptyMap()))) <= MAXIMO

fun escreverAlteracoes(
    codigo: String, uid: String, porEnviar: List<Alteracao>, chave: String, codigoDaApp: String,
    catalogo: Map<String, Produto>,
): SmsPronto? {
    val ids = mutableListOf<String>()
    val partes = mutableListOf<String>()
    for (alteracao in porEnviar) {
        val parte = paraSms(alteracao, catalogo)
        if (tamanho(partes + parte) <= MAXIMO) {
            partes += parte
            ids += alteracao.id
        }
    }
    if (ids.isEmpty()) return null
    return SmsPronto(escrever(codigo, uid, "A" + partes.joinToString(","), chave, codigoDaApp), ids)
}

fun escreverRecibo(codigo: String, uid: String, ids: List<String>, chave: String, codigoDaApp: String): String =
    escrever(codigo, uid, "R" + ids.joinToString(","), chave, codigoDaApp)

fun lerSms(texto: String, codigo: String, chave: String): SmsLido? {
    val (assinado, lista, autor, tipo, corpo, assinatura) =
        MENSAGEM.matchEntire(texto.trim())?.destructured ?: return null
    val certa = assinar(assinado, chave)
    if (!MessageDigest.isEqual(certa.toByteArray(), assinatura.toByteArray()) || lista != codigo) return null

    val partes = corpo.split(",")
    if (tipo == "R") return SmsLido(autor, emptyList(), partes.filter { ID.matches(it) })
    return SmsLido(autor, partes.mapNotNull { daSms(it, codigo, autor) }, emptyList())
}

fun completar(alteracao: Alteracao, autor: Membro, produto: Produto?): Alteracao? {
    val comAutor = alteracao.copy(autor = autor.uid, autorNome = autor.nome)
    return when (alteracao.tipo) {
        TipoAlteracao.DESMARCAR, TipoAlteracao.REMOVER -> comAutor
        TipoAlteracao.ADICIONAR, TipoAlteracao.MARCAR ->
            if (eVosso(alteracao.produtoId)) comAutor.takeIf { it.nome.isNotEmpty() }
            else produto?.let {
                val preco = if (alteracao.preco > 0) alteracao.preco else it.preco
                comAutor.copy(nome = it.nome, emoji = it.emoji, preco = preco)
            }
    }
}

private fun tamanho(partes: List<String>): Int =
    escrever("K7MP2Q", "autor0", "A" + partes.joinToString(","), "chave", "codigo-app0").toByteArray().size

private fun escrever(codigo: String, uid: String, corpo: String, chave: String, codigoDaApp: String): String {
    val texto = "Cesto $codigo ${uid.take(LETRAS_DO_AUTOR)} $corpo"
    return "$texto ${assinar(texto, chave)}\n$codigoDaApp"
}

private fun assinar(texto: String, chave: String): String {
    val mac = Mac.getInstance("HmacSHA256")
    mac.init(SecretKeySpec(chave.toByteArray(), "HmacSHA256"))
    return mac.doFinal(texto.toByteArray())
        .take(LETRAS_DA_ASSINATURA)
        .map { LETRAS[it.toInt() and 31] }
        .joinToString("")
}

private fun paraSms(alteracao: Alteracao, catalogo: Map<String, Produto>): String =
    alteracao.id + LETRA.getValue(alteracao.tipo) + alteracao.produtoId.removePrefix("p") +
        alteracao.quantidade.toString().padStart(2, '0') +
        alteracao.hora.toString(36).padStart(8, '0') + alteracao.vistos.joinToString("") +
        precoENome(alteracao, catalogo)

// o que o outro telemóvel não sabe pelo catálogo: o preço mudado e os artigos escritos à mão
private fun precoENome(alteracao: Alteracao, catalogo: Map<String, Produto>): String {
    val centimos = "." + (alteracao.preco * 100).roundToInt()
    return when {
        alteracao.nome.isEmpty() -> ""
        eVosso(alteracao.produtoId) -> centimos + "." + URLEncoder.encode(alteracao.nome, "UTF-8")
        alteracao.preco != catalogo[alteracao.produtoId]?.preco -> centimos
        else -> ""
    }
}

private fun daSms(texto: String, codigo: String, autor: String): Alteracao? {
    val (id, letra, produto, quantidade, hora, vistos, centimos, nome) = ALTERACAO.matchEntire(texto)?.destructured ?: return null
    return Alteracao(
        id = id,
        codigo = codigo,
        produtoId = if (eVosso(produto)) produto else "p$produto",
        tipo = LETRA.entries.first { it.value == letra }.key,
        autor = autor,
        autorNome = "",
        hora = hora.toLong(36),
        quantidade = quantidade.toInt(),
        vistos = vistos.chunked(8),
        preco = (centimos.toIntOrNull() ?: 0) / 100.0,
        nome = runCatching { URLDecoder.decode(nome, "UTF-8") }.getOrDefault(""),
    )
}

package pt.umaia.cesto.data

import pt.umaia.cesto.data.model.Alteracao
import pt.umaia.cesto.data.model.Produto
import java.security.MessageDigest
import java.text.Normalizer
import java.util.Locale

const val LETRAS_DO_NOME = 30

private val PRECO = Regex("[0-9]{1,4}([,.][0-9]{1,2})?")

// sem acentos, maiúsculas nem espaços a mais
fun simplificar(texto: String): String =
    Normalizer.normalize(texto.trim().lowercase(), Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .replace(Regex("\\s+"), " ")

// o id sai do nome, para dois telemóveis sem rede darem o mesmo
fun idDoArtigo(nome: String): String {
    val resumo = MessageDigest.getInstance("SHA-256").digest(simplificar(nome).toByteArray())
    return "x" + resumo.take(6).map { LETRAS[it.toInt() and 31] }.joinToString("")
}

fun eVosso(produtoId: String): Boolean = produtoId.startsWith("x")

// o que já se escreveu nesta lista, com o último nome e preço
fun artigosVossos(alteracoes: List<Alteracao>): List<Produto> =
    alteracoes.filter { eVosso(it.produtoId) && it.nome.isNotEmpty() }
        .groupBy { it.produtoId }
        .map { (id, dele) ->
            val ultima = dele.maxWith(maisRecente)
            Produto(id = id, nome = ultima.nome, preco = ultima.preco, emoji = "")
        }
        .sortedBy { simplificar(it.nome) }

fun lerPreco(texto: String): Double? =
    texto.replace("€", "").trim().takeIf { PRECO.matches(it) }?.replace(',', '.')?.toDouble()

fun escreverPreco(preco: Double): String =
    if (preco == 0.0) "" else String.format(Locale.forLanguageTag("pt-PT"), "%.2f", preco)

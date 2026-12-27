package pt.umaia.cesto.data

import pt.umaia.cesto.data.model.Alteracao
import pt.umaia.cesto.data.model.Membro
import pt.umaia.cesto.data.model.TipoAlteracao

private val NUMERO = Regex("[+]?[0-9]{4,15}")

fun limparNumero(texto: String): String {
    val mais = if (texto.trimStart().startsWith("+")) "+" else ""
    return mais + texto.filter { it in '0'..'9' }
}

fun numeroValido(numero: String): Boolean = NUMERO.matches(numero)

fun quemMandou(autor: String, uid: String, membros: List<Membro>): Membro? =
    membros.filter { it.uid.startsWith(autor) }.singleOrNull()?.takeIf { it.uid != uid }

fun textoDoAviso(
    novas: List<Alteracao>, nomes: Map<String, String>, todas: List<Alteracao> = novas,
): String {
    val mudancas = mudancas(todas)
    val linhas = novas.filter { it.tipo != TipoAlteracao.REMOVER || it.id !in mudancas }
    return linhas.joinToString("\n") { alteracao ->
        val produto = nomes[alteracao.produtoId] ?: "Produto"
        val feito = when (alteracao.tipo) {
            TipoAlteracao.ADICIONAR ->
                if (alteracao.vistos.isEmpty()) "acrescentado à lista" else "agora são ${alteracao.quantidade}"
            TipoAlteracao.MARCAR -> "já está no carrinho"
            TipoAlteracao.DESMARCAR -> "saiu do carrinho"
            TipoAlteracao.REMOVER -> "tirado da lista"
        }
        "$produto: $feito"
    }
}

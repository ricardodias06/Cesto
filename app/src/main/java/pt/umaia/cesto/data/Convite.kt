package pt.umaia.cesto.data

private const val INSTALAR = "https://github.com/ricardodias06/Cesto/releases/latest"

private val CODIGO = Regex("\\b[A-Z0-9]{6}\\b")

fun convite(codigo: String): String =
    "Entra na minha lista de compras na Cesto. O código é $codigo.\n\nSe ainda não tens a app: $INSTALAR"

// serve para o que se escreve e para o convite colado inteiro
fun limparCodigo(texto: String): String =
    CODIGO.find(texto)?.value
        ?: texto.uppercase().filter { it in 'A'..'Z' || it in '0'..'9' }.take(6)

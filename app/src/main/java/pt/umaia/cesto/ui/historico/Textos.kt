package pt.umaia.cesto.ui.historico

import pt.umaia.cesto.data.model.Depois
import pt.umaia.cesto.data.model.Gesto
import pt.umaia.cesto.util.formatarPreco
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val PORTUGUES = Locale.forLanguageTag("pt-PT")

fun textoDoGesto(gesto: Gesto, quem: String?): String {
    val (eu, outro) = when (gesto) {
        Gesto.JUNTOU -> "Juntaste" to "juntou"
        Gesto.APANHOU -> "Apanhaste" to "apanhou"
        Gesto.DESMARCOU -> "Desmarcaste" to "desmarcou"
        Gesto.REMOVEU -> "Removeste" to "removeu"
        Gesto.REPOS -> "Repuseste" to "repôs"
        Gesto.MUDOU -> "Mudaste" to "mudou"
    }
    return if (quem == null) eu else "$quem $outro"
}

fun textoDaMudanca(depois: Depois): String {
    val (quantidade, nome, preco) = depois
    val partes = listOfNotNull(nome?.let { "para “$it”" }, quantidade?.let { "para $it" })
    return when {
        preco == null -> partes
        partes.isEmpty() -> listOf(if (preco == 0.0) "e ficou sem preço" else "para ${formatarPreco(preco)} cada")
        else -> partes + if (preco == 0.0) "sem preço" else "a ${formatarPreco(preco)}"
    }.joinToString(", ")
}

fun textoDoDia(hora: Long, agora: Long): String = when (escrever(hora, "yyyyMMdd")) {
    escrever(agora, "yyyyMMdd") -> "Hoje"
    escrever(diaAntes(agora), "yyyyMMdd") -> "Ontem"
    else -> escrever(hora, "d 'de' MMMM")
}

fun textoDaHora(hora: Long): String = escrever(hora, "HH:mm")

fun textoDeQuemTirou(quem: String?, hora: Long, agora: Long): String {
    val dia = textoDoDia(hora, agora)
    val quando = if (dia == "Hoje" || dia == "Ontem") dia.lowercase() else "a $dia"
    return "${if (quem == null) "Tiraste" else "$quem tirou"} $quando às ${textoDaHora(hora)}"
}

private fun escrever(hora: Long, formato: String): String = SimpleDateFormat(formato, PORTUGUES).format(Date(hora))

private fun diaAntes(agora: Long): Long =
    Calendar.getInstance().apply {
        timeInMillis = agora
        add(Calendar.DAY_OF_YEAR, -1)
    }.timeInMillis

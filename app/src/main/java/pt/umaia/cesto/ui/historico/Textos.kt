package pt.umaia.cesto.ui.historico

import pt.umaia.cesto.data.model.Gesto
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
    }
    return if (quem == null) eu else "$quem $outro"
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

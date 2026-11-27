package pt.umaia.cesto.util

import java.util.Locale
/* converte, por exemplo, 1.5 em '1,50 €' */

fun formatarPreco(valor: Double): String =
    String.format(Locale.forLanguageTag("pt-PT"), "%.2f €", valor)
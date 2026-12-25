package pt.umaia.cesto.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import pt.umaia.cesto.R

val Montserrat = FontFamily(
    Font(R.font.montserrat_regular, FontWeight.Normal),
    Font(R.font.montserrat_medium, FontWeight.Medium),
    Font(R.font.montserrat_semibold, FontWeight.SemiBold),
    Font(R.font.montserrat_bold, FontWeight.Bold),
)

// todos os tamanhos de letra da app
object Letra {
    val marca = letra(64, 64, FontWeight.Bold)
    val codigo = letra(52, 60, FontWeight.SemiBold)
    val total = letra(26, 32, FontWeight.SemiBold)
    val titulo = letra(24, 30, FontWeight.SemiBold)
    val subtitulo = letra(19, 26, FontWeight.SemiBold)
    val nome = letra(16, 22, FontWeight.Medium)
    val forte = letra(15, 22, FontWeight.SemiBold)
    val texto = letra(15, 22, FontWeight.Normal)
    val nota = letra(13, 18, FontWeight.Normal, CestoColors.TintaClara)
}

private fun letra(tamanho: Int, linha: Int, peso: FontWeight, cor: Color = CestoColors.Tinta) = TextStyle(
    fontFamily = Montserrat,
    fontWeight = peso,
    fontSize = tamanho.sp,
    lineHeight = linha.sp,
    color = cor,
)

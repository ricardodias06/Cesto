package pt.umaia.cesto.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

object Icones {
    val Cesto by lazy {
        icone("Cesto", 1.7f,
            "M3 10h18", "M5 10l1.5 8.4A2 2 0 0 0 8.5 20h7a2 2 0 0 0 2-1.6L19 10",
            "M8.5 10l3-6", "M15.5 10l-3-6", "M10 13.5v3", "M14 13.5v3")
    }
    val Mais by lazy { icone("Mais", 2f, "M12 5v14", "M5 12h14") }
    val Menos by lazy { icone("Menos", 2f, "M5 12h14") }
    val Fechar by lazy { icone("Fechar", 2f, "M6 6l12 12", "M18 6L6 18") }
    val Verificar by lazy { icone("Verificar", 2.2f, "M5 12.5l4.5 4.5L19 7.5") }
    val DoisVistos by lazy { icone("DoisVistos", 2.2f, "M2.5 12.5L7 17l8.5-9", "M11.5 16l1 1 9-9") }
    val Relogio by lazy { icone("Relogio", 2.2f, circulo(12f, 12f, 8.5f), "M12 7.5V12l3 2") }
    val Sms by lazy {
        icone(
            "Sms", 2.2f,
            "M4 5.5H20a1 1 0 0 1 1 1v9a1 1 0 0 1-1 1H9L4.5 20v-3.5H4a1 1 0 0 1-1-1v-9a1 1 0 0 1 1-1z",
            "M8 11h.01M12 11h.01M16 11h.01",
        )
    }
    val Voltar by lazy { icone("Voltar", 2f, "M19 12H5", "M11 6l-6 6 6 6") }
    val Loja by lazy { icone("Loja", 1.8f, "M4 4h16l1.5 5h-19z", "M4 9v11h16V9", "M9.5 20v-5.5h5V20") }
    val Carrinho by lazy {
        icone("Carrinho", 1.8f, circulo(9f, 20f, 1.3f), circulo(18f, 20f, 1.3f),
            "M2.5 3h2.6l2.4 12.5h11.3l2-8.5H6.1")
    }
    val Sair by lazy {
        icone("Sair", 2f, "M15 4h3a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2h-3", "M10 16l-4-4 4-4", "M6 12h10")
    }
    val Alerta by lazy { icone("Alerta", 2f, circulo(12f, 12f, 9f), "M12 7.5v5.5", "M12 16.5v0.5") }
    val SemRede by lazy {
        icone("SemRede", 1.6f, "M7.5 18.5H17a4 4 0 0 0 1.3-7.8 6 6 0 0 0-10.2-3.3",
            "M5.6 9.6A4.5 4.5 0 0 0 7.5 18.5", "M3 3l18 18")
    }
    val SemWifi by lazy {
        icone("SemWifi", 1.9f, "M3 3l18 18", "M8.5 16.4a5 5 0 0 1 7 0", "M5 12.9a10 10 0 0 1 5.2-2.7",
            "M14.5 10.4A10 10 0 0 1 19 12.9", "M2 9.3a15 15 0 0 1 4.3-2.7", "M10.5 5.1A15 15 0 0 1 22 9.3",
            "M12 20v0.5")
    }
}

private fun circulo(cx: Float, cy: Float, r: Float) =
    "M${cx - r} $cy a$r $r 0 1 0 ${2 * r} 0 a$r $r 0 1 0 ${-2 * r} 0"

private fun icone(nome: String, espessura: Float, vararg caminhos: String): ImageVector =
    ImageVector.Builder(
        name = nome,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        for (d in caminhos) {
            addPath(
                pathData = addPathNodes(d),
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = espessura,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }
    }.build()
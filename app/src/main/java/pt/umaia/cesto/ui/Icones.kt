package pt.umaia.cesto.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

object Icones {
    val Mais by lazy { icone("Mais", 2.4f, "M12 5v14", "M5 12h14") }
    val Menos by lazy { icone("Menos", 2.4f, "M5 12h14") }
    val Fechar by lazy { icone("Fechar", 2f, "M6 6l12 12", "M18 6L6 18") }
    val Cima by lazy { icone("Cima", 2f, "M12 19V5", "M6 11l6-6 6 6") }
    val Baixo by lazy { icone("Baixo", 2f, "M12 5v14", "M6 13l6 6 6-6") }
    val Voltar by lazy { icone("Voltar", 2f, "M20 12H5", "M11 6l-6 6 6 6") }
    val Visto by lazy { icone("Visto", 2.4f, "M5 12.5l4.5 4.5L19 7.5") }
    val DoisVistos by lazy { icone("DoisVistos", 2.4f, "M2.5 12.5L7 17l8.5-9", "M12.5 17l9-9") }
    val Relogio by lazy {
        icone("Relogio", 2.4f, "M12 3.5a8.5 8.5 0 1 1 0 17a8.5 8.5 0 0 1 0-17z", "M12 7.5V12l3 2")
    }
}

private fun icone(nome: String, espessura: Float, vararg caminhos: String): ImageVector =
    ImageVector.Builder(nome, 24.dp, 24.dp, 24f, 24f).apply {
        for (caminho in caminhos) {
            addPath(
                pathData = addPathNodes(caminho),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = espessura,
                strokeLineCap = StrokeCap.Square,
            )
        }
    }.build()

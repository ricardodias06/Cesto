package pt.umaia.cesto.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val cores = lightColorScheme(
    primary = CestoColors.Verde,
    background = CestoColors.Papel,
    surface = CestoColors.Papel,
    onSurface = CestoColors.Tinta,
    error = CestoColors.Erro,
)

@Composable
fun CestoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = cores,
        // um texto sem estilo também fica em montserrat
        typography = Typography(bodyLarge = Letra.texto),
        content = content,
    )
}

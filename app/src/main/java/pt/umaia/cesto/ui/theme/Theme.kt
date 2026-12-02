package pt.umaia.cesto.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val CestoColorScheme = lightColorScheme(
    primary = CestoColors.Primary,
    onPrimary = CestoColors.OnPrimary,
    primaryContainer = CestoColors.Selecionado,
    onPrimaryContainer = CestoColors.SobreSelecionado,
    secondaryContainer = CestoColors.Selecionado,
    onSecondaryContainer = CestoColors.SobreSelecionado,
    background = CestoColors.Background,
    onBackground = CestoColors.Text,
    surface = CestoColors.Background,
    onSurface = CestoColors.Text,
    surfaceVariant = CestoColors.Barra,
    onSurfaceVariant = CestoColors.SecondaryText,
    surfaceContainer = CestoColors.Barra,
    surfaceContainerHighest = CestoColors.Surface,
    outline = CestoColors.Border,
    outlineVariant = CestoColors.ContornoSuave,
    error = CestoColors.Erro,
    errorContainer = CestoColors.ErroFundo,
    onErrorContainer = CestoColors.ErroTexto,
)

@Composable
fun CestoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CestoColorScheme,
        typography = Typography,
        content = content,
    )
}
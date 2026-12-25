package pt.umaia.cesto

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import pt.umaia.cesto.ui.Navegacao
import pt.umaia.cesto.ui.theme.CestoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // a app é sempre clara, também com o telemóvel em modo escuro
        val barras = SystemBarStyle.light(Color.TRANSPARENT, Color.BLACK)
        enableEdgeToEdge(statusBarStyle = barras, navigationBarStyle = barras)
        setContent {
            CestoTheme {
                Navegacao()
            }
        }
    }
}

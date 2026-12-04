package pt.umaia.cesto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import pt.umaia.cesto.ui.Navegacao
import pt.umaia.cesto.ui.theme.CestoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CestoTheme {
                Navegacao()
            }
        }
    }
}
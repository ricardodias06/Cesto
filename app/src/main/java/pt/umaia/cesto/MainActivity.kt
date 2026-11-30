package pt.umaia.cesto

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import pt.umaia.cesto.ui.entrada.EntradaScreen
import pt.umaia.cesto.ui.entrada.EntradaViewModel
import pt.umaia.cesto.ui.theme.CestoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CestoTheme {
                val vm: EntradaViewModel = viewModel()
                val contexto = LocalContext.current

                EntradaScreen(
                    estado = vm.estado,
                    onNomeChange = vm::mudarNome,
                    onCodigoChange = vm::mudarCodigo,
                    onCriar = {
                        vm.criarLista()
                        if (vm.estado.pronto) {
                            Toast.makeText(
                                contexto,
                                "Lista criada por ${vm.estado.nome}!",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    onEntrar = {
                        vm.entrarNaLista()
                        if (vm.estado.pronto) {
                            Toast.makeText(
                                contexto,
                                "A entrar na lista ${vm.estado.codigo}...",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                )
            }
        }
    }
}
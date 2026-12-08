package pt.umaia.cesto.ui

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import pt.umaia.cesto.data.Preferencias
import pt.umaia.cesto.data.RegistoSync
import pt.umaia.cesto.ui.detalhe.DetalheScreen
import pt.umaia.cesto.ui.detalhe.DetalheViewModel
import pt.umaia.cesto.ui.entrada.EntradaScreen
import pt.umaia.cesto.ui.entrada.EntradaViewModel
import pt.umaia.cesto.ui.produtos.ProdutosScreen
import pt.umaia.cesto.ui.produtos.ProdutosViewModel

const val ROTA_ENTRADA = "entrada"
const val ROTA_PRODUTOS = "produtos"
const val ROTA_DETALHE = "detalhe/{id}"

@Composable
fun Navegacao() {
    val nav = rememberNavController()
    val contexto = LocalContext.current
    val preferencias = remember { Preferencias(contexto) }
    val lista by preferencias.lista.collectAsState(initial = null)

    LaunchedEffect(lista?.codigo) {
        lista?.codigo?.let { RegistoSync.ouvirMembros(it) }
    }

    val mostrarCodigo = {
        Toast.makeText(contexto, "Lista ${lista?.codigo.orEmpty()}: em breve", Toast.LENGTH_SHORT).show()
    }
    val emBreve = {
        Toast.makeText(contexto, "Em breve: lista partilhada", Toast.LENGTH_SHORT).show()
    }

    NavHost(navController = nav, startDestination = ROTA_ENTRADA) {

        composable(ROTA_ENTRADA) {
            val vm: EntradaViewModel = viewModel()
            LaunchedEffect(vm.estado.pronto) {
                if (vm.estado.pronto) {
                    nav.navigate(ROTA_PRODUTOS) {
                        popUpTo(ROTA_ENTRADA) { inclusive = true }
                    }
                }
            }
            EntradaScreen(
                estado = vm.estado,
                onNomeChange = vm::mudarNome,
                onCodigoChange = vm::mudarCodigo,
                onCriar = vm::criarLista,
                onEntrar = vm::entrarNaLista,
            )
        }

        composable(ROTA_PRODUTOS) { ecra ->
            val vm: ProdutosViewModel = viewModel()
            ProdutosScreen(
                estado = vm.estado,
                onFiltro = vm::escolherFiltro,
                onProdutoClick = { id -> if (ecra.ativo()) nav.navigate("detalhe/$id") },
                onLista = mostrarCodigo,
            )
        }

        composable(ROTA_DETALHE) { ecra ->
            val vm: DetalheViewModel = viewModel()
            DetalheScreen(
                estado = vm.estado,
                onVoltar = { if (ecra.ativo()) nav.popBackStack() },
                onDiminuir = vm::diminuir,
                onAumentar = vm::aumentar,
                onAdicionar = emBreve,
            )
        }
    }
}

private fun NavBackStackEntry.ativo(): Boolean =
    lifecycle.currentState == Lifecycle.State.RESUMED

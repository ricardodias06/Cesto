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
import kotlinx.coroutines.launch
import pt.umaia.cesto.CestoApp
import pt.umaia.cesto.data.Preferencias
import pt.umaia.cesto.data.RegistoSync
import pt.umaia.cesto.data.RepositorioFila
import pt.umaia.cesto.data.RepositorioItens
import pt.umaia.cesto.data.model.Abordagem
import pt.umaia.cesto.ui.detalhe.DetalheScreen
import pt.umaia.cesto.ui.detalhe.DetalheViewModel
import pt.umaia.cesto.ui.entrada.EntradaScreen
import pt.umaia.cesto.ui.entrada.EntradaViewModel
import pt.umaia.cesto.ui.lista.ListaScreen
import pt.umaia.cesto.ui.lista.ListaViewModel
import pt.umaia.cesto.ui.produtos.ProdutosScreen
import pt.umaia.cesto.ui.produtos.ProdutosViewModel

const val ROTA_ENTRADA = "entrada"
const val ROTA_PRODUTOS = "produtos"
const val ROTA_DETALHE = "detalhe/{id}"
const val ROTA_LISTA = "lista"

@Composable
fun Navegacao() {
    val nav = rememberNavController()
    val contexto = LocalContext.current
    val preferencias = remember { Preferencias(contexto) }
    val lista by preferencias.lista.collectAsState(initial = null)

    val baseDados = (contexto.applicationContext as CestoApp).baseDados

    LaunchedEffect(Unit) { RepositorioFila.enviar(baseDados.fila()) }

    LaunchedEffect(lista) {
        val atual = lista ?: return@LaunchedEffect
        RegistoSync.abordagem = atual.abordagem
        launch { RegistoSync.ouvirMembros(atual.codigo) }
        launch {
            when (atual.abordagem) {
                Abordagem.A -> RepositorioItens.manterCopia(atual.codigo, baseDados.itens())
                Abordagem.B -> RepositorioFila.receber(atual.codigo, baseDados.fila())
            }
        }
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
                onTrocarAbordagem = {
                    val abordagem = vm.trocarAbordagem()
                    Toast.makeText(contexto, "Listas novas: abordagem $abordagem", Toast.LENGTH_SHORT).show()
                },
            )
        }

        composable(ROTA_PRODUTOS) { ecra ->
            val vm: ProdutosViewModel = viewModel()
            ProdutosScreen(
                estado = vm.estado,
                onFiltro = vm::escolherFiltro,
                onProdutoClick = { id -> if (ecra.ativo()) nav.navigate("detalhe/$id") },
                onLista = { if (ecra.ativo()) nav.navigate(ROTA_LISTA) { launchSingleTop = true } },
            )
        }

        composable(ROTA_DETALHE) { ecra ->
            val vm: DetalheViewModel = viewModel()
            DetalheScreen(
                estado = vm.estado,
                onVoltar = { if (ecra.ativo()) nav.popBackStack() },
                onDiminuir = vm::diminuir,
                onAumentar = vm::aumentar,
                onAdicionar = {
                    vm.adicionar {
                        Toast.makeText(contexto, "Adicionado à lista", Toast.LENGTH_SHORT).show()
                        if (ecra.ativo()) nav.popBackStack()
                    }
                },
            )
        }

        composable(ROTA_LISTA) { ecra ->
            val vm: ListaViewModel = viewModel()
            ListaScreen(
                estado = vm.estado,
                onMarcar = vm::marcar,
                onRemover = vm::remover,
                onSair = {
                    vm.sair {
                        nav.navigate(ROTA_ENTRADA) {
                            popUpTo(nav.graph.id) { inclusive = true }
                        }
                    }
                },
                onProdutos = { if (ecra.ativo()) nav.popBackStack(ROTA_PRODUTOS, inclusive = false) },
            )
        }
    }
}

private fun NavBackStackEntry.ativo(): Boolean =
    lifecycle.currentState == Lifecycle.State.RESUMED

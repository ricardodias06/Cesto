package pt.umaia.cesto.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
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
import pt.umaia.cesto.data.RepositorioSms
import pt.umaia.cesto.data.convite
import pt.umaia.cesto.data.eVosso
import pt.umaia.cesto.data.escutarSms
import pt.umaia.cesto.data.internet
import pt.umaia.cesto.data.model.Abordagem
import pt.umaia.cesto.data.model.ModoSms
import pt.umaia.cesto.data.podeAvisar
import pt.umaia.cesto.ui.artigo.ArtigoScreen
import pt.umaia.cesto.ui.artigo.ArtigoViewModel
import pt.umaia.cesto.ui.detalhe.DetalheScreen
import pt.umaia.cesto.ui.detalhe.DetalheViewModel
import pt.umaia.cesto.ui.entrada.EntradaScreen
import pt.umaia.cesto.ui.entrada.EntradaViewModel
import pt.umaia.cesto.ui.historico.HistoricoScreen
import pt.umaia.cesto.ui.historico.HistoricoViewModel
import pt.umaia.cesto.ui.lista.ListaScreen
import pt.umaia.cesto.ui.lista.ListaViewModel
import pt.umaia.cesto.ui.opcoes.OpcoesScreen
import pt.umaia.cesto.ui.opcoes.OpcoesViewModel
import pt.umaia.cesto.ui.opcoes.OrdemScreen
import pt.umaia.cesto.ui.produtos.ProdutosScreen
import pt.umaia.cesto.ui.produtos.ProdutosViewModel
import pt.umaia.cesto.ui.sms.GuiaSmsScreen
import pt.umaia.cesto.ui.sms.GuiaSmsViewModel

const val ROTA_ENTRADA = "entrada"
const val ROTA_PRODUTOS = "produtos"
const val ROTA_DETALHE = "detalhe/{id}"
const val ROTA_NOVO = "novo/{nome}"
const val ROTA_MUDAR = "mudar/{id}"
const val ROTA_LISTA = "lista"
const val ROTA_HISTORICO = "historico"
const val ROTA_OPCOES = "opcoes"
const val ROTA_ORDEM = "ordem"
const val ROTA_SMS = "sms"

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
                Abordagem.B -> {
                    launch { RepositorioFila.religarLogo(internet(contexto.applicationContext)) }
                    launch { RepositorioSms.enviar(contexto.applicationContext, atual.codigo, baseDados.fila()) }
                    launch {
                        preferencias.modoSms.collect { modo ->
                            if (modo == ModoSms.LIGADO || modo == ModoSms.SO_RECEBE) escutarSms(contexto.applicationContext)
                        }
                    }
                    RepositorioFila.receber(atual.codigo, baseDados.fila())
                }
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
            // a procura fica limpa para o próximo artigo
            val abrir = { rota: String ->
                if (ecra.ativo()) {
                    nav.navigate(rota)
                    vm.procurar("")
                }
            }
            ProdutosScreen(
                estado = vm.estado,
                onFiltro = vm::escolherFiltro,
                onProdutoClick = { abrir(if (eVosso(it.id)) "novo/${Uri.encode(it.nome)}" else "detalhe/${it.id}") },
                onProcura = vm::procurar,
                onJuntar = { nome -> abrir("novo/${Uri.encode(nome)}") },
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

        listOf(ROTA_NOVO, ROTA_MUDAR).forEach { rota ->
            composable(rota) { ecra ->
                val vm: ArtigoViewModel = viewModel()
                ArtigoScreen(
                    estado = vm.estado,
                    onVoltar = { if (ecra.ativo()) nav.popBackStack() },
                    onNomeChange = vm::mudarNome,
                    onPrecoChange = vm::mudarPreco,
                    onDiminuir = vm::diminuir,
                    onAumentar = vm::aumentar,
                    onCategoria = vm::escolherCategoria,
                    onGuardar = {
                        vm.guardar {
                            if (rota == ROTA_NOVO) Toast.makeText(contexto, "Adicionado à lista", Toast.LENGTH_SHORT).show()
                            if (ecra.ativo()) nav.popBackStack()
                        }
                    },
                )
            }
        }

        composable(ROTA_LISTA) { ecra ->
            val vm: ListaViewModel = viewModel()
            val abrirSms = { nav.navigate(ROTA_SMS) { launchSingleTop = true } }
            LaunchedEffect(vm.estado.perguntarSms) { if (vm.estado.perguntarSms) abrirSms() }
            ListaScreen(
                estado = vm.estado,
                onMarcar = vm::marcar,
                onRemover = vm::remover,
                onFicamOsDois = vm::ficamOsDois,
                onRepor = vm::repor,
                onMudar = { item -> if (ecra.ativo()) nav.navigate("mudar/${item.produtoId}") },
                onHistorico = { if (ecra.ativo()) nav.navigate(ROTA_HISTORICO) { launchSingleTop = true } },
                onSms = { if (ecra.ativo()) abrirSms() },
                onOpcoes = { if (ecra.ativo()) nav.navigate(ROTA_OPCOES) { launchSingleTop = true } },
                onConvidar = { if (ecra.ativo()) convidar(contexto, vm.estado.codigo) },
                onProdutos = { if (ecra.ativo()) nav.popBackStack(ROTA_PRODUTOS, inclusive = false) },
            )
        }

        composable(ROTA_OPCOES) { ecra ->
            val vm: OpcoesViewModel = viewModel()
            OpcoesScreen(
                estado = vm.estado,
                onVoltar = { if (ecra.ativo()) nav.popBackStack() },
                onConvidar = { if (ecra.ativo()) convidar(contexto, vm.estado.codigo) },
                onOrdem = { if (ecra.ativo()) nav.navigate(ROTA_ORDEM) { launchSingleTop = true } },
                onSms = { if (ecra.ativo()) nav.navigate(ROTA_SMS) { launchSingleTop = true } },
                onSair = {
                    vm.sair {
                        nav.navigate(ROTA_ENTRADA) {
                            popUpTo(nav.graph.id) { inclusive = true }
                        }
                    }
                },
            )
        }

        composable(ROTA_ORDEM) { ecra ->
            val vm: OpcoesViewModel = viewModel()
            OrdemScreen(vm.estado.ordem, onVoltar = { if (ecra.ativo()) nav.popBackStack() }, onMover = vm::mover)
        }

        composable(ROTA_HISTORICO) { ecra ->
            val vm: HistoricoViewModel = viewModel()
            HistoricoScreen(
                historico = vm.historico,
                onVoltar = { if (ecra.ativo()) nav.popBackStack() },
                onRepor = vm::repor,
            )
        }

        composable(ROTA_SMS) {
            val vm: GuiaSmsViewModel = viewModel()
            val voltar = { nav.popBackStack(ROTA_SMS, inclusive = true) }
            val pedirAvisos = rememberLauncherForActivityResult(RequestPermission()) { voltar() }
            val acabar = {
                if (podeAvisar(contexto)) voltar() else pedirAvisos.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
            val pedirDepois = rememberLauncherForActivityResult(RequestPermission()) { dada ->
                if (dada) {
                    vm.permitido()
                    acabar()
                } else {
                    vm.recusado()
                }
            }
            val definicoes = rememberLauncherForActivityResult(StartActivityForResult()) {
                pedirDepois.launch(Manifest.permission.SEND_SMS)
            }
            val pedirAntes = rememberLauncherForActivityResult(RequestPermission()) { dada ->
                if (dada) {
                    vm.permitido()
                    acabar()
                } else {
                    definicoes.launch(
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", contexto.packageName, null))
                    )
                }
            }
            GuiaSmsScreen(
                estado = vm.estado,
                onNumeroChange = vm::mudarNumero,
                onContinuar = {
                    vm.guardarNumero {
                        if (vm.estado.permitido) acabar() else pedirAntes.launch(Manifest.permission.SEND_SMS)
                    }
                },
                onDesligar = { vm.desligar { voltar() } },
                onVoltar = { voltar() },
            )
        }
    }
}

// abre a janela de partilha do android
private fun convidar(contexto: Context, codigo: String) {
    val mensagem = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, convite(codigo))
    contexto.startActivity(Intent.createChooser(mensagem, null))
}

private fun NavBackStackEntry.ativo(): Boolean =
    lifecycle.currentState == Lifecycle.State.RESUMED

package pt.umaia.cesto.ui.lista

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pt.umaia.cesto.data.model.Entrega
import pt.umaia.cesto.data.model.EstadoDoItem
import pt.umaia.cesto.data.model.ItemLista
import pt.umaia.cesto.ui.Aviso
import pt.umaia.cesto.ui.BarraNavegacao
import pt.umaia.cesto.ui.Botao
import pt.umaia.cesto.ui.BotaoTexto
import pt.umaia.cesto.ui.Ecra
import pt.umaia.cesto.ui.Icones
import pt.umaia.cesto.ui.Linha
import pt.umaia.cesto.ui.Mensagem
import pt.umaia.cesto.ui.Preco
import pt.umaia.cesto.ui.Risco
import pt.umaia.cesto.ui.etiqueta
import pt.umaia.cesto.ui.theme.CestoColors
import pt.umaia.cesto.ui.theme.CestoTheme
import pt.umaia.cesto.ui.theme.Letra
import pt.umaia.cesto.util.formatarPreco

private const val SEM_INTERNET =
    "Sem internet. Estás a ver a cópia guardada no telemóvel; as alterações são enviadas quando a ligação voltar."

private const val POR_SMS =
    "Sem dados móveis. As alterações seguem por SMS; o relógio mostra o que ainda não chegou à outra pessoa."

@Composable
fun ListaScreen(
    estado: ListaEstado,
    onMarcar: (ItemLista) -> Unit,
    onRemover: (ItemLista) -> Unit,
    onSair: () -> Unit,
    onProdutos: () -> Unit,
    onFicamOsDois: (ItemLista) -> Unit = {},
    onSms: () -> Unit = {},
    onHistorico: () -> Unit = {},
    onRepor: (ItemLista) -> Unit = {},
    onMudar: (ItemLista) -> Unit = {},
) {
    var aSair by rememberSaveable { mutableStateOf(false) }
    Ecra {
        Cabecalho(estado, onHistorico, onSms, onSair = { aSair = true })

        if (aSair) {
            Aviso(
                texto = "Para voltares a entrar, precisas deste código. Guarda-o antes de sair.",
                titulo = "Sair da lista ${estado.codigo}?",
                decisao = true,
            ) {
                BotaoTexto("Sair da lista", onSair, noAviso = true)
                BotaoTexto("Ficar", { aSair = false }, noAviso = true)
            }
        }

        Box(Modifier.weight(1f).fillMaxSize()) {
            when {
                !estado.carregado -> Unit
                estado.linhas.isEmpty() -> Vazia(estado.codigo, onProdutos)
                else -> LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
                    items(estado.linhas, key = { it.produtoId }) { item ->
                        if (estado.saiu(item)) LinhaRemovida(item) { onRepor(item) } else LinhaDaLista(
                            item = item,
                            meu = item.apanhadoPor == estado.uid,
                            estado = estado.estados[item.produtoId],
                            membros = estado.outrosMembros,
                            onMarcar = { onMarcar(item) },
                            onRemover = { onRemover(item) },
                            onMudar = if (estado.temHistorico) ({ onMudar(item) }) else null,
                        )
                    }
                }
            }
        }

        Risco(forte = true)
        AvisosDaLista(estado, onMarcar, onFicamOsDois, onSms)
        Total(estado)
        BarraNavegacao(naLista = true, onProdutos = onProdutos)
    }
}

// em baixo, para a lista não descer quando aparecem
@Composable
private fun AvisosDaLista(
    estado: ListaEstado, onMarcar: (ItemLista) -> Unit, onFicamOsDois: (ItemLista) -> Unit, onSms: () -> Unit,
) {
    if (estado.online == false) {
        val podeLigarSms = estado.temSms && !estado.smsPronto
        Aviso(
            texto = if (estado.smsPronto) POR_SMS else SEM_INTERNET,
            acoes = if (podeLigarSms) ({ BotaoTexto("Opções de SMS", onSms, noAviso = true) }) else null,
        )
    }
    estado.aDobrar?.let { item ->
        val outros = estado.estados[item.produtoId]?.outros.orEmpty()
        Aviso(mensagemADobrar(outros), titulo = "${item.nome} a dobrar", decisao = true) {
            BotaoTexto("Tiro o meu", { onMarcar(item) }, noAviso = true)
            BotaoTexto(
                texto = if (outros.size > 1) "Ficam todos" else "Ficam os dois",
                onClick = { onFicamOsDois(item) },
                noAviso = true,
            )
        }
    }
}

@Composable
private fun Cabecalho(estado: ListaEstado, onHistorico: () -> Unit, onSms: () -> Unit, onSair: () -> Unit) {
    val online = estado.online != false
    Column(Modifier.padding(start = 20.dp, top = 12.dp, end = 20.dp, bottom = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Lista ${estado.codigo}", Modifier.weight(1f), style = Letra.titulo, letterSpacing = 1.sp)
            BotaoTexto("Sair", onSair)
        }
        Row(Modifier, Arrangement.spacedBy(24.dp), Alignment.CenterVertically) {
            Text(
                text = textoDaLigacao(estado).orEmpty(),
                style = Letra.nota,
                color = if (online) CestoColors.TintaClara else CestoColors.Tinta,
                fontWeight = if (online) FontWeight.Normal else FontWeight.SemiBold,
                modifier = Modifier.weight(1f).padding(vertical = 6.dp),
            )
            if (estado.temHistorico) BotaoTexto("Histórico", onHistorico)
            textoDoSms(estado)?.let { BotaoTexto(it, onSms) }
        }
    }
    Risco(forte = true)
}

@Composable
private fun LinhaDaLista(
    item: ItemLista,
    meu: Boolean,
    estado: EstadoDoItem?,
    membros: List<String>,
    onMarcar: () -> Unit,
    onRemover: () -> Unit,
    onMudar: (() -> Unit)?,
) {
    val aDobrar = estado?.aDobrar == true
    Linha(
        nome = item.nome,
        modifier = if (onMudar == null) Modifier else Modifier.clickable(onClickLabel = "Mudar", onClick = onMudar),
        riscado = item.apanhado,
        quantos = item.quantidade,
        mudavel = onMudar != null,
        antes = { Caixa(item, onMarcar) },
        notas = {
            textoDoCarrinho(item, meu, estado?.carrinhos ?: 1, estado?.faltam ?: 0)?.let { texto ->
                Text(
                    text = texto,
                    style = Letra.nota,
                    color = if (aDobrar) CestoColors.Tinta else CestoColors.TintaClara,
                    fontWeight = if (aDobrar) FontWeight.SemiBold else FontWeight.Normal,
                    modifier = if (aDobrar) Modifier.etiqueta() else Modifier,
                )
            }
            estado?.entrega?.let { AteOndeChegou(it, membros) }
        },
        depois = {
            if (item.preco == 0.0) Text("Sem preço", style = Letra.nota, softWrap = false)
            else Preco(formatarPreco(item.subtotal), claro = item.apanhado)
            Icon(
                imageVector = Icones.Fechar,
                contentDescription = "Remover ${item.nome}",
                tint = CestoColors.TintaClara,
                modifier = Modifier
                    .clickable(role = Role.Button, onClick = onRemover)
                    .padding(start = 14.dp, top = 8.dp, bottom = 8.dp)
                    .size(18.dp),
            )
        },
    )
}

// fica no sítio do produto durante 10 segundos
@Composable
private fun LinhaRemovida(item: ItemLista, onRepor: () -> Unit) {
    Row(
        modifier = Modifier.background(CestoColors.Sombra).heightIn(min = 56.dp).padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "${item.nome} saiu da lista",
            style = Letra.nota,
            modifier = Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite },
        )
        BotaoTexto("Repor", onRepor, descricao = "Repor ${item.nome}")
    }
}

@Composable
private fun Caixa(item: ItemLista, onMarcar: () -> Unit) {
    Box(
        modifier = Modifier
            .toggleable(value = item.apanhado, role = Role.Checkbox, onValueChange = { onMarcar() })
            .semantics { contentDescription = item.nome }
            .padding(end = 12.dp, top = 6.dp, bottom = 6.dp)
            .size(26.dp)
            .background(if (item.apanhado) CestoColors.Verde else CestoColors.Papel)
            .border(2.dp, if (item.apanhado) CestoColors.Verde else CestoColors.Contorno),
        contentAlignment = Alignment.Center,
    ) {
        if (item.apanhado) Icon(Icones.Visto, null, Modifier.size(20.dp), tint = CestoColors.Papel)
    }
}

// até onde chegou a alteração: relógio, um visto ou dois
@Composable
private fun AteOndeChegou(entrega: Entrega, membros: List<String>) {
    val icone = when (entrega) {
        Entrega.SO_AQUI, Entrega.SMS_ENVIADO -> Icones.Relogio
        Entrega.NO_SERVIDOR -> Icones.Visto
        Entrega.NO_OUTRO, Entrega.NO_OUTRO_POR_SMS -> Icones.DoisVistos
        Entrega.VEIO_POR_SMS -> null
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        if (icone != null) Icon(icone, null, Modifier.size(16.dp), tint = CestoColors.TintaClara)
        Text(textoDaEntrega(entrega, membros), style = Letra.nota)
    }
}

@Composable
private fun Vazia(codigo: String, onProdutos: () -> Unit) {
    Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
        Mensagem(
            titulo = "A lista está vazia",
            texto = "Junta produtos no separador Produtos. Para outra pessoa entrar, dá-lhe este código:",
        )
        Text(codigo, Modifier.padding(vertical = 20.dp), style = Letra.codigo, letterSpacing = 3.sp)
        Botao("Ver produtos", onProdutos, principal = false)
    }
}

@Composable
private fun Total(estado: ListaEstado) {
    Row(Modifier.padding(20.dp, 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text("Total estimado", style = Letra.forte)
            Text(textoDoResumo(estado), style = Letra.nota)
        }
        Text(formatarPreco(estado.total), style = Letra.total)
    }
}

private val itensFalsos = listOf(
    ItemLista("K7MP2Q", "p01", "Leite Meio-Gordo 1L", "", 0.89, 2, "outro", "Pessoa 1"),
    ItemLista("K7MP2Q", "p07", "Bananas (kg)", "", 1.19, 1, "eu", "Pessoa 2"),
    ItemLista("K7MP2Q", "p13", "Azeite Virgem Extra 750ml", "", 6.99, 1),
)

private val estadosFalsos = mapOf(
    "p01" to EstadoDoItem(null, listOf("A", "B"), euTenho = true, outros = listOf("Pessoa 1")),
    "p07" to EstadoDoItem(Entrega.NO_OUTRO, listOf("C"), euTenho = true, outros = emptyList()),
)

@Preview(name = "Lista, a dobrar", widthDp = 412, heightDp = 917)
@Composable
private fun ListaPreview() {
    val estado = ListaEstado(
        codigo = "K7MP2Q", uid = "eu", itens = itensFalsos, online = true, carregado = true,
        estados = estadosFalsos, outrosMembros = listOf("Pessoa 1"), temSms = true, temHistorico = true,
    )
    CestoTheme { ListaScreen(estado, {}, {}, {}, {}) }
}

@Preview(name = "Lista vazia", widthDp = 412, heightDp = 917)
@Composable
private fun ListaVaziaPreview() {
    CestoTheme { ListaScreen(ListaEstado("K7MP2Q", online = true, carregado = true), {}, {}, {}, {}) }
}

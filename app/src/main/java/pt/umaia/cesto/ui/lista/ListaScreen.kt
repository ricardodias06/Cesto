package pt.umaia.cesto.ui.lista

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pt.umaia.cesto.data.model.Entrega
import pt.umaia.cesto.data.model.EstadoDoItem
import pt.umaia.cesto.data.model.ItemLista
import pt.umaia.cesto.ui.BarraNavegacao
import pt.umaia.cesto.ui.Icones
import pt.umaia.cesto.ui.Separador
import pt.umaia.cesto.ui.theme.CestoColors
import pt.umaia.cesto.ui.theme.CestoTheme
import pt.umaia.cesto.util.formatarPreco

@Composable
fun ListaScreen(
    estado: ListaEstado,
    onMarcar: (ItemLista) -> Unit,
    onRemover: (ItemLista) -> Unit,
    onSair: () -> Unit,
    onProdutos: () -> Unit,
    modifier: Modifier = Modifier,
    onFicamOsDois: (ItemLista) -> Unit = {},
    onSms: () -> Unit = {},
) {
    Column(
        modifier
            .fillMaxSize()
            .background(CestoColors.Background)
            .statusBarsPadding()
    ) {
        BarraSuperior(estado, onSms, onSair)

        if (estado.online == false) AvisoSemInternet(estado, onSms)

        estado.aDobrar?.let { item ->
            AvisoADobrar(
                nome = item.nome,
                outros = estado.estados[item.produtoId]?.outros.orEmpty(),
                onTirar = { onMarcar(item) },
                onFicar = { onFicamOsDois(item) },
            )
        }

        Box(Modifier.weight(1f)) {
            when {
                !estado.carregado -> Unit
                estado.itens.isEmpty() -> Vazia(estado.codigo, onProdutos)
                else -> LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, top = 4.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(estado.itens, key = { it.produtoId }) { item ->
                        ItemDaLista(
                            item = item,
                            meu = item.apanhadoPor == estado.uid,
                            estado = estado.estados[item.produtoId],
                            membros = estado.outrosMembros,
                            onMarcar = { onMarcar(item) },
                            onRemover = { onRemover(item) },
                        )
                    }
                }
            }
        }

        BarraDoTotal(estado)

        BarraNavegacao(atual = Separador.LISTA, onProdutos = onProdutos, onLista = {})
    }
}

internal fun textoDaLigacao(estado: ListaEstado): String? = when {
    estado.online == null -> null
    estado.online -> "online"
    estado.smsPronto -> "sem dados · SMS"
    else -> "sem internet"
}

@Composable
private fun BarraSuperior(estado: ListaEstado, onSms: () -> Unit, onSair: () -> Unit) {
    val online = estado.online == true
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Lista partilhada",
                color = CestoColors.Text,
                fontSize = 24.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.Medium,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = estado.codigo,
                    color = CestoColors.Text,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier
                        .background(CestoColors.Realce, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                )
                textoDaLigacao(estado)?.let { texto ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier
                                .size(8.dp)
                                .background(if (online) CestoColors.Online else CestoColors.Erro, CircleShape)
                        )
                        Text(
                            text = texto,
                            color = if (online) CestoColors.SecondaryText else CestoColors.ErroTexto,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            fontWeight = if (online) FontWeight.Normal else FontWeight.Medium,
                        )
                    }
                }
                if (estado.temSms && online) {
                    Icon(
                        imageVector = Icones.Sms,
                        contentDescription = "Envio por SMS",
                        tint = if (estado.smsPronto) CestoColors.Primary else CestoColors.SecondaryText,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(role = Role.Button, onClick = onSms)
                            .padding(6.dp)
                            .size(18.dp),
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .height(40.dp)
                .clip(RoundedCornerShape(20.dp))
                .clickable(onClick = onSair)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icones.Sair,
                contentDescription = null,
                tint = CestoColors.Primary,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = "Sair",
                color = CestoColors.Primary,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun AvisoSemInternet(estado: ListaEstado, onSms: () -> Unit) {
    Row(
        modifier = Modifier
            .padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
            .fillMaxWidth()
            .background(CestoColors.ErroFundo, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = Icones.SemWifi,
            contentDescription = null,
            tint = CestoColors.ErroTexto,
            modifier = Modifier.size(20.dp),
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = if (estado.smsPronto) {
                    "Sem dados móveis. As alterações seguem por SMS; o relógio mostra o que ainda não chegou à outra pessoa."
                } else {
                    "Sem internet. Estás a ver a cópia guardada no telemóvel; as alterações são enviadas quando a ligação voltar."
                },
                color = CestoColors.ErroTexto,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )
            if (estado.temSms && !estado.smsPronto) Acao("Opções de SMS", onSms)
        }
    }
}

@Composable
private fun AvisoADobrar(nome: String, outros: List<String>, onTirar: () -> Unit, onFicar: () -> Unit) {
    Row(
        modifier = Modifier
            .padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
            .fillMaxWidth()
            .background(CestoColors.PromoFundo, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = Icones.Alerta,
            contentDescription = null,
            tint = CestoColors.PromoTexto,
            modifier = Modifier.size(20.dp),
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "$nome a dobrar",
                color = CestoColors.PromoTexto,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = mensagemADobrar(outros),
                color = CestoColors.PromoTexto,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                Acao("Tiro o meu", onTirar)
                Acao(if (outros.size > 1) "Ficam todos" else "Ficam os dois", onFicar)
            }
        }
    }
}

@Composable
private fun Acao(texto: String, onClick: () -> Unit) {
    Text(
        text = texto,
        color = CestoColors.Primary,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.clickable(role = Role.Button, onClick = onClick),
    )
}

@Composable
private fun AteOndeChegou(entrega: Entrega, membros: List<String>) {
    val cor = when (entrega) {
        Entrega.NO_OUTRO, Entrega.NO_OUTRO_POR_SMS, Entrega.VEIO_POR_SMS -> CestoColors.Primary
        else -> CestoColors.SecondaryText
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = when (entrega) {
                Entrega.SO_AQUI, Entrega.SMS_ENVIADO -> Icones.Relogio
                Entrega.NO_SERVIDOR -> Icones.Verificar
                Entrega.NO_OUTRO -> Icones.DoisVistos
                Entrega.NO_OUTRO_POR_SMS, Entrega.VEIO_POR_SMS -> Icones.Sms
            },
            contentDescription = null,
            tint = cor,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = textoDaEntrega(entrega, membros),
            color = cor,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun ItemDaLista(
    item: ItemLista,
    meu: Boolean,
    estado: EstadoDoItem?,
    membros: List<String>,
    onMarcar: () -> Unit,
    onRemover: () -> Unit,
) {
    val forma = RoundedCornerShape(16.dp)
    val aDobrar = estado?.aDobrar == true
    val corTexto = if (item.apanhado) CestoColors.SecondaryText else CestoColors.Text
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(forma)
            .background(CestoColors.Surface)
            .border(1.dp, CestoColors.Divider, forma)
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .toggleable(value = item.apanhado, role = Role.Checkbox, onValueChange = { onMarcar() })
                .semantics { contentDescription = item.nome },
            contentAlignment = Alignment.Center,
        ) {
            if (item.apanhado) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .background(CestoColors.Primary, RoundedCornerShape(5.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icones.Verificar,
                        contentDescription = null,
                        tint = CestoColors.OnPrimary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            } else {
                Box(
                    Modifier
                        .size(22.dp)
                        .border(2.dp, CestoColors.Border, RoundedCornerShape(5.dp))
                )
            }
        }

        Box(
            modifier = Modifier
                .size(44.dp)
                .background(CestoColors.Barra, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text(item.emoji, fontSize = 24.sp, lineHeight = 29.sp)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "${item.quantidade} ×",
                    color = corTexto,
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = item.nome,
                    color = corTexto,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    modifier = Modifier.weight(1f),
                )
            }
            Text(
                text = when {
                    !item.apanhado -> "Por apanhar"
                    aDobrar -> if (estado.carrinhos == 2) "Nos dois carrinhos" else "Em ${estado.carrinhos} carrinhos"
                    meu -> "No teu carrinho"
                    else -> "No carrinho da ${item.apanhadoNome.orEmpty()}"
                },
                color = when {
                    !item.apanhado -> CestoColors.SecondaryText
                    aDobrar -> CestoColors.PromoTexto
                    meu -> CestoColors.Primary
                    else -> CestoColors.PromoTexto
                },
                fontSize = 13.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Medium,
            )
            estado?.entrega?.let { AteOndeChegou(it, membros) }
        }

        Text(
            text = formatarPreco(item.subtotal),
            color = corTexto,
            fontSize = 15.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Medium,
        )

        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .clickable(onClick = onRemover),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icones.Fechar,
                contentDescription = "Remover ${item.nome}",
                tint = CestoColors.SecondaryText,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun Vazia(codigo: String, onProdutos: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 40.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .background(CestoColors.Realce, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icones.Carrinho,
                contentDescription = null,
                tint = CestoColors.Label,
                modifier = Modifier.size(44.dp),
            )
        }
        Text(
            text = "A lista está vazia",
            color = CestoColors.Text,
            fontSize = 20.sp,
            lineHeight = 28.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "Adiciona produtos no separador Produtos. Partilha o código $codigo para mais pessoas entrarem.",
            color = CestoColors.SecondaryText,
            fontSize = 15.sp,
            lineHeight = 22.sp,
            textAlign = TextAlign.Center,
        )
        OutlinedButton(
            onClick = onProdutos,
            modifier = Modifier
                .width(180.dp)
                .height(48.dp),
            shape = RoundedCornerShape(26.dp),
            border = BorderStroke(1.dp, CestoColors.Border),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = CestoColors.Primary),
            contentPadding = PaddingValues(horizontal = 24.dp),
        ) {
            Text("Ver produtos", fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun BarraDoTotal(estado: ListaEstado) {
    Column(Modifier.background(CestoColors.Surface)) {
        HorizontalDivider(thickness = 1.dp, color = CestoColors.Divider)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column {
                    Text(
                        text = "Total estimado",
                        color = CestoColors.Text,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = if (estado.itens.isEmpty()) "Sem produtos"
                        else "${estado.noCarrinho} de ${estado.itens.size} no carrinho",
                        color = CestoColors.SecondaryText,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                    )
                }
                Text(
                    text = formatarPreco(estado.total),
                    color = CestoColors.Text,
                    fontSize = 24.sp,
                    lineHeight = 32.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            if (estado.itens.isNotEmpty()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(CestoColors.Realce)
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(estado.noCarrinho.toFloat() / estado.itens.size)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(3.dp))
                            .background(CestoColors.Primary)
                    )
                }
            }
        }
    }
}

private val itensFalsos = listOf(
    ItemLista("K7MP2Q", "p01", "Leite Meio-Gordo 1L", "🥛", 0.89, 2, "outro", "Pessoa 1"),
    ItemLista("K7MP2Q", "p05", "Pão de Forma 500g", "🍞", 1.39, 1),
    ItemLista("K7MP2Q", "p07", "Bananas (kg)", "🍌", 1.19, 1, "eu", "Pessoa 2"),
    ItemLista("K7MP2Q", "p13", "Azeite Virgem Extra 750ml", "🫒", 6.99, 1),
    ItemLista("K7MP2Q", "p14", "Café Moído 250g", "☕", 3.49, 1),
    ItemLista("K7MP2Q", "p20", "Papel Higiénico (12 rolos)", "🧻", 4.99, 1, "outro", "Pessoa 1"),
)

@Preview(name = "Lista", showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun ListaPreview() {
    CestoTheme {
        ListaScreen(ListaEstado("K7MP2Q", "Pessoa 2", "eu", itensFalsos, online = true, carregado = true), {}, {}, {}, {})
    }
}

@Preview(name = "Lista — vazia", showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun ListaVaziaPreview() {
    CestoTheme {
        ListaScreen(ListaEstado("K7MP2Q", "Pessoa 2", "eu", online = true, carregado = true), {}, {}, {}, {})
    }
}

@Preview(name = "Lista — sem internet", showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun ListaSemInternetPreview() {
    CestoTheme {
        ListaScreen(ListaEstado("K7MP2Q", "Pessoa 2", "eu", itensFalsos, online = false, carregado = true), {}, {}, {}, {})
    }
}

private val estadosFalsos = mapOf(
    "p05" to EstadoDoItem(Entrega.NO_SERVIDOR, listOf("A"), euTenho = true, outros = emptyList()),
    "p07" to EstadoDoItem(Entrega.NO_OUTRO, listOf("B"), euTenho = true, outros = emptyList()),
    "p13" to EstadoDoItem(Entrega.SO_AQUI, listOf("C"), euTenho = true, outros = emptyList()),
)

@Preview(name = "Lista — até onde chegou (B)", showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun ListaEntregaPreview() {
    val itens = itensFalsos.map {
        if (it.produtoId in estadosFalsos) it.copy(apanhadoPor = "eu", apanhadoNome = "Pessoa 2") else it
    }
    val estado = ListaEstado("K7MP2Q", "Pessoa 2", "eu", itens, online = true, carregado = true, estados = estadosFalsos,
        outrosMembros = listOf("Pessoa 1"))
    CestoTheme { ListaScreen(estado, {}, {}, {}, {}) }
}

@Preview(name = "Lista — a dobrar (B)", showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun ListaADobrarPreview() {
    val estados = mapOf("p01" to EstadoDoItem(null, listOf("A", "B"), euTenho = true, outros = listOf("Pessoa 1")))
    val estado = ListaEstado("K7MP2Q", "Pessoa 2", "eu", itensFalsos, online = true, carregado = true, estados = estados,
        outrosMembros = listOf("Pessoa 1"))
    CestoTheme { ListaScreen(estado, {}, {}, {}, {}) }
}

@Preview(name = "Lista — sem dados, por SMS (B)", showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun ListaSmsPreview() {
    val estados = mapOf(
        "p01" to EstadoDoItem(Entrega.VEIO_POR_SMS, listOf("A"), euTenho = false, outros = listOf("Pessoa 1")),
        "p07" to EstadoDoItem(Entrega.NO_OUTRO_POR_SMS, listOf("B"), euTenho = true, outros = emptyList()),
        "p13" to EstadoDoItem(Entrega.SO_AQUI, emptyList(), euTenho = false, outros = emptyList()),
    )
    val estado = ListaEstado("K7MP2Q", "Pessoa 2", "eu", itensFalsos, online = false, carregado = true,
        estados = estados, outrosMembros = listOf("Pessoa 1"), temSms = true, smsPronto = true)
    CestoTheme { ListaScreen(estado, {}, {}, {}, {}) }
}

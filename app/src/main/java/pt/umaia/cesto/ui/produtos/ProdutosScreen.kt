package pt.umaia.cesto.ui.produtos

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pt.umaia.cesto.data.ProdutosFalsos
import pt.umaia.cesto.data.model.Produto
import pt.umaia.cesto.ui.BarraNavegacao
import pt.umaia.cesto.ui.Icones
import pt.umaia.cesto.ui.Selo
import pt.umaia.cesto.ui.Separador
import pt.umaia.cesto.ui.theme.CestoColors
import pt.umaia.cesto.ui.theme.CestoTheme
import pt.umaia.cesto.util.formatarPreco

@Composable
fun ProdutosScreen(
    estado: ProdutosEstado,
    onFiltro: (String) -> Unit,
    onProdutoClick: (String) -> Unit,
    onLista: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxSize()
            .background(CestoColors.Background)
            .statusBarsPadding()
    ) {
        Text(
            text = "Produtos",
            color = CestoColors.Text,
            fontSize = 24.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
        )

        LazyRow(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(estado.filtros) { filtro ->
                Filtro(
                    texto = filtro,
                    escolhido = filtro == estado.filtro,
                    onClick = { onFiltro(filtro) },
                )
            }
        }

        Box(Modifier.weight(1f)) {
            when {
                estado.aCarregar -> ACarregar()
                estado.erro != null -> Erro(estado.erro)
                else -> LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, top = 4.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(estado.visiveis, key = { it.id }) { produto ->
                        CartaoProduto(produto, onClick = { onProdutoClick(produto.id) })
                    }
                }
            }
        }

        BarraNavegacao(atual = Separador.PRODUTOS, onProdutos = {}, onLista = onLista)
    }
}

@Composable
private fun Filtro(texto: String, escolhido: Boolean, onClick: () -> Unit) {
    val forma = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .height(40.dp)
            .clip(forma)
            .background(if (escolhido) CestoColors.Selecionado else CestoColors.Surface)
            .border(1.dp, if (escolhido) CestoColors.Selecionado else CestoColors.ContornoSuave, forma)
            .selectable(selected = escolhido, onClick = onClick, role = Role.RadioButton)
            .padding(start = if (escolhido) 12.dp else 16.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (escolhido) {
            Icon(
                imageVector = Icones.Verificar,
                contentDescription = null,
                tint = CestoColors.SobreSelecionado,
                modifier = Modifier.size(18.dp),
            )
        }
        Text(
            text = texto,
            color = if (escolhido) CestoColors.SobreSelecionado else CestoColors.Text,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun CartaoProduto(produto: Produto, onClick: () -> Unit) {
    val forma = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(forma)
            .background(CestoColors.Surface)
            .border(1.dp, CestoColors.Divider, forma)
            .clickable(onClick = onClick)
            .padding(13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .background(CestoColors.Barra, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text(produto.emoji, fontSize = 30.sp, lineHeight = 36.sp)
        }

        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = produto.nome,
                color = CestoColors.Text,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = produto.categoria,
                color = CestoColors.SecondaryText,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            )
        }

        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = formatarPreco(produto.preco),
                color = CestoColors.Text,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Bold,
            )
            if (produto.emPromocao) Selo("PROMOÇÃO")
        }
    }
}

@Composable
private fun ACarregar() {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 40.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        CircularProgressIndicator(
            color = CestoColors.Primary,
            trackColor = CestoColors.Selecionado,
            strokeWidth = 4.dp,
            gapSize = 0.dp,
            modifier = Modifier.size(48.dp),
        )
        Text(
            text = "A carregar produtos…",
            color = CestoColors.SecondaryText,
            fontSize = 15.sp,
            lineHeight = 22.sp,
        )
    }
}

@Composable
private fun Erro(mensagem: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 40.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .background(CestoColors.ErroFundo, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icones.SemRede,
                contentDescription = null,
                tint = CestoColors.ErroTexto,
                modifier = Modifier.size(44.dp),
            )
        }
        Text(
            text = mensagem,
            color = CestoColors.Text,
            fontSize = 20.sp,
            lineHeight = 28.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "Verifica a ligação à internet.",
            color = CestoColors.SecondaryText,
            fontSize = 15.sp,
            lineHeight = 22.sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(name = "Produtos", showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun ProdutosPreview() {
    CestoTheme {
        ProdutosScreen(ProdutosEstado(produtos = ordenar(ProdutosFalsos.lista)), {}, {}, {})
    }
}

@Preview(name = "Produtos — a carregar", showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun ProdutosACarregarPreview() {
    CestoTheme {
        ProdutosScreen(ProdutosEstado(aCarregar = true), {}, {}, {})
    }
}

@Preview(name = "Produtos — erro", showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun ProdutosErroPreview() {
    CestoTheme {
        ProdutosScreen(ProdutosEstado(erro = "Não foi possível carregar os produtos."), {}, {}, {})
    }
}
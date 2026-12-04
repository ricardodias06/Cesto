package pt.umaia.cesto.ui.detalhe

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pt.umaia.cesto.data.ProdutosFalsos
import pt.umaia.cesto.data.model.Produto
import pt.umaia.cesto.ui.Centro
import pt.umaia.cesto.ui.Icones
import pt.umaia.cesto.ui.Selo
import pt.umaia.cesto.ui.theme.CestoColors
import pt.umaia.cesto.ui.theme.CestoTheme
import pt.umaia.cesto.util.formatarPreco

@Composable
fun DetalheScreen(
    estado: DetalheEstado,
    onVoltar: () -> Unit,
    onDiminuir: () -> Unit,
    onAumentar: () -> Unit,
    onAdicionar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxSize()
            .background(CestoColors.Background)
            .statusBarsPadding()
    ) {
        BarraSuperior(onVoltar)

        val produto = estado.produto
        if (produto == null) {
            Centro { CircularProgressIndicator(color = CestoColors.Primary) }
        } else {
            Conteudo(produto, Modifier.weight(1f))
            Rodape(estado, onDiminuir, onAumentar, onAdicionar)
        }
    }
}

@Composable
private fun Conteudo(produto: Produto, modifier: Modifier) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(start = 24.dp, top = 8.dp, end = 24.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Imagem(produto)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = produto.categoria,
                color = CestoColors.SecondaryText,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )
            Text(
                text = produto.nome,
                color = CestoColors.Text,
                fontSize = 28.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = formatarPreco(produto.preco),
                color = CestoColors.Primary,
                fontSize = 32.sp,
                lineHeight = 40.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Text(
            text = produto.descricao,
            color = CestoColors.Label,
            fontSize = 16.sp,
            lineHeight = 24.sp,
        )
    }
}

@Composable
private fun BarraSuperior(onVoltar: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(onClickLabel = "Voltar", onClick = onVoltar),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icones.Voltar, contentDescription = "Voltar", tint = CestoColors.Text, modifier = Modifier.size(24.dp))
        }
        Text(
            text = "Detalhe do produto",
            color = CestoColors.Text,
            fontSize = 22.sp,
            lineHeight = 28.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun Imagem(produto: Produto) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp)
            .background(CestoColors.Barra, RoundedCornerShape(28.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(produto.emoji, fontSize = 120.sp, lineHeight = 144.sp)
        if (produto.emPromocao) {
            Selo(
                texto = "EM PROMOÇÃO",
                grande = true,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp),
            )
        }
    }
}

@Composable
private fun Rodape(
    estado: DetalheEstado,
    onDiminuir: () -> Unit,
    onAumentar: () -> Unit,
    onAdicionar: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(CestoColors.Surface)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(thickness = 1.dp, color = CestoColors.Divider)
        Column(
            modifier = Modifier.padding(start = 24.dp, top = 16.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BotaoRedondo(Icones.Menos, "Diminuir", ativo = estado.quantidade > 1, onClick = onDiminuir)
                Box(Modifier.padding(horizontal = 4.dp).width(48.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = "${estado.quantidade}",
                        color = CestoColors.Text,
                        fontSize = 22.sp,
                        lineHeight = 28.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                BotaoRedondo(Icones.Mais, "Aumentar", ativo = estado.quantidade < 99, onClick = onAumentar)

                Spacer(Modifier.weight(1f))

                Column(horizontalAlignment = Alignment.End) {
                    Text("Total", color = CestoColors.SecondaryText, fontSize = 13.sp, lineHeight = 18.sp)
                    Text(
                        text = formatarPreco(estado.total),
                        color = CestoColors.Text,
                        fontSize = 20.sp,
                        lineHeight = 26.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Button(
                onClick = onAdicionar,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CestoColors.Primary,
                    contentColor = CestoColors.OnPrimary,
                ),
                contentPadding = PaddingValues(horizontal = 24.dp),
            ) {
                Icon(Icones.Carrinho, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Adicionar à lista", fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun BotaoRedondo(icone: ImageVector, descricao: String, ativo: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(CestoColors.Surface)
            .border(BorderStroke(1.dp, CestoColors.ContornoSuave), CircleShape)
            .clickable(enabled = ativo, onClickLabel = descricao, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icone,
            contentDescription = descricao,
            tint = if (ativo) CestoColors.Text else CestoColors.Placeholder,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Preview(name = "Detalhe", showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun DetalhePreview() {
    CestoTheme {
        DetalheScreen(
            estado = DetalheEstado(produto = ProdutosFalsos.lista.first { it.id == "p05" }),
            onVoltar = {}, onDiminuir = {}, onAumentar = {}, onAdicionar = {},
        )
    }
}
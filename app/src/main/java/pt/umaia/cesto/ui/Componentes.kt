package pt.umaia.cesto.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pt.umaia.cesto.ui.theme.CestoColors

@Composable
fun Centro(conteudo: @Composable () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        conteudo()
    }
}

@Composable
fun Selo(texto: String, modifier: Modifier = Modifier, grande: Boolean = false) {
    Text(
        text = texto,
        color = CestoColors.PromoTexto,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.4.sp,
        modifier = modifier
            .background(CestoColors.PromoFundo, RoundedCornerShape(50))
            .padding(
                horizontal = if (grande) 12.dp else 8.dp,
                vertical = if (grande) 6.dp else 3.dp,
            ),
    )
}

enum class Separador { PRODUTOS, LISTA }

@Composable
fun BarraNavegacao(
    atual: Separador,
    onProdutos: () -> Unit,
    onLista: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CestoColors.Barra)
            .navigationBarsPadding()
            .height(80.dp),
    ) {
        ItemBarra("Produtos", Icones.Loja, atual == Separador.PRODUTOS, onProdutos, Modifier.weight(1f))
        ItemBarra("Lista", Icones.Carrinho, atual == Separador.LISTA, onLista, Modifier.weight(1f))
    }
}

@Composable
private fun ItemBarra(
    rotulo: String,
    icone: ImageVector,
    escolhido: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .selectable(selected = escolhido, onClick = onClick, role = Role.Tab),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
    ) {
        Box(
            modifier = Modifier
                .size(width = 64.dp, height = 32.dp)
                .background(
                    if (escolhido) CestoColors.Selecionado else CestoColors.Barra,
                    RoundedCornerShape(16.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icone,
                contentDescription = null,
                tint = if (escolhido) CestoColors.SobreSelecionado else CestoColors.Label,
                modifier = Modifier.size(24.dp),
            )
        }
        Text(
            text = rotulo,
            color = if (escolhido) CestoColors.Text else CestoColors.Label,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            fontWeight = if (escolhido) FontWeight.Bold else FontWeight.Medium,
        )
    }
}
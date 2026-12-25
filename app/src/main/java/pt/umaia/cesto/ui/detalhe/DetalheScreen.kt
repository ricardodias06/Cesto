package pt.umaia.cesto.ui.detalhe

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pt.umaia.cesto.data.ProdutosFalsos
import pt.umaia.cesto.data.model.Produto
import pt.umaia.cesto.ui.Botao
import pt.umaia.cesto.ui.BotaoIcone
import pt.umaia.cesto.ui.Ecra
import pt.umaia.cesto.ui.Icones
import pt.umaia.cesto.ui.Rodape
import pt.umaia.cesto.ui.Topo
import pt.umaia.cesto.ui.theme.CestoColors
import pt.umaia.cesto.ui.theme.CestoTheme
import pt.umaia.cesto.ui.theme.Letra
import pt.umaia.cesto.util.formatarPreco

@Composable
fun DetalheScreen(
    estado: DetalheEstado,
    onVoltar: () -> Unit,
    onDiminuir: () -> Unit,
    onAumentar: () -> Unit,
    onAdicionar: () -> Unit,
) {
    Ecra {
        Topo("Produto", onVoltar)

        if (estado.produto == null) {
            Text("A carregar o produto…", Modifier.padding(20.dp, 28.dp))
        } else {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp, 12.dp)) {
                Etiqueta(estado.produto)
            }
            Rodape {
                Quantidade(estado, onDiminuir, onAumentar)
                Botao("Adicionar à lista", onAdicionar)
            }
        }
    }
}

// etiqueta de prateleira, amarela se houver promoção
@Composable
private fun Etiqueta(produto: Produto) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(if (produto.emPromocao) CestoColors.Etiqueta else CestoColors.Papel)
            .border(1.5.dp, CestoColors.Tinta)
            .padding(18.dp)
    ) {
        Text(produto.nome, style = Letra.titulo)
        Text(produto.descricao, Modifier.padding(top = 6.dp, bottom = 28.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = if (produto.emPromocao) "${produto.categoria}, em promoção" else produto.categoria,
                style = Letra.forte,
                modifier = Modifier.weight(1f).padding(end = 12.dp, bottom = 10.dp),
            )
            Text(formatarPreco(produto.preco), style = Letra.codigo, letterSpacing = (-2).sp, softWrap = false)
        }
    }
}

@Composable
private fun Quantidade(estado: DetalheEstado, onDiminuir: () -> Unit, onAumentar: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        BotaoIcone(Icones.Menos, "Diminuir", onDiminuir, contorno = true, ativo = estado.quantidade > 1)
        Text("${estado.quantidade}", Modifier.padding(horizontal = 18.dp), style = Letra.titulo)
        BotaoIcone(Icones.Mais, "Aumentar", onAumentar, contorno = true, ativo = estado.quantidade < 99)
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
            Text("Total", style = Letra.nota)
            Text(formatarPreco(estado.total), style = Letra.titulo, textAlign = TextAlign.End)
        }
    }
}

@Preview(name = "Produto em promoção", widthDp = 412, heightDp = 917)
@Composable
private fun DetalhePreview() {
    val produto = ProdutosFalsos.lista.first { it.emPromocao }
    CestoTheme { DetalheScreen(DetalheEstado(produto, quantidade = 3), {}, {}, {}, {}) }
}

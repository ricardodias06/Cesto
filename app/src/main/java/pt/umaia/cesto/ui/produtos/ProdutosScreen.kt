package pt.umaia.cesto.ui.produtos

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import pt.umaia.cesto.data.ProdutosFalsos
import pt.umaia.cesto.data.model.Produto
import pt.umaia.cesto.ui.BarraNavegacao
import pt.umaia.cesto.ui.Ecra
import pt.umaia.cesto.ui.Grupo
import pt.umaia.cesto.ui.Linha
import pt.umaia.cesto.ui.Mensagem
import pt.umaia.cesto.ui.Preco
import pt.umaia.cesto.ui.Risco
import pt.umaia.cesto.ui.Separador
import pt.umaia.cesto.ui.etiqueta
import pt.umaia.cesto.ui.theme.CestoTheme
import pt.umaia.cesto.ui.theme.Letra
import pt.umaia.cesto.util.formatarPreco

@Composable
fun ProdutosScreen(
    estado: ProdutosEstado,
    onFiltro: (String) -> Unit,
    onProdutoClick: (String) -> Unit,
    onLista: () -> Unit,
) {
    Ecra {
        Text("Produtos", Modifier.padding(start = 20.dp, top = 14.dp), style = Letra.titulo)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            items(estado.filtros) { filtro ->
                Separador(filtro, filtro == estado.filtro, onClick = { onFiltro(filtro) })
            }
        }
        Risco()

        Box(Modifier.weight(1f).fillMaxSize()) {
            when {
                estado.aCarregar -> Text("A carregar produtos…", Modifier.padding(20.dp, 28.dp))
                estado.erro != null -> Box(Modifier.padding(horizontal = 20.dp)) {
                    Mensagem(estado.erro, "Verifica a ligação à internet. A app volta a tentar sozinha.")
                }
                else -> ListaDeProdutos(estado, onProdutoClick)
            }
        }

        BarraNavegacao(naLista = false, onLista = onLista)
    }
}

@Composable
private fun ListaDeProdutos(estado: ProdutosEstado, onProdutoClick: (String) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
        estado.grupos.forEach { (categoria, produtos) ->
            // com uma categoria escolhida, o filtro já diz o nome dela
            if (categoria != estado.filtro) item(key = categoria) { Grupo(categoria) }
            items(produtos, key = { it.id }) { LinhaProduto(it) { onProdutoClick(it.id) } }
        }
    }
}

@Composable
private fun LinhaProduto(produto: Produto, onClick: () -> Unit) {
    Linha(
        nome = produto.nome,
        modifier = Modifier.clickable(onClick = onClick),
        notas = { if (produto.emPromocao) Text("Em promoção", style = Letra.nota) },
        depois = {
            Preco(formatarPreco(produto.preco), if (produto.emPromocao) Modifier.etiqueta() else Modifier)
        },
    )
}

@Preview(name = "Produtos", widthDp = 412, heightDp = 917)
@Composable
private fun ProdutosPreview() {
    CestoTheme { ProdutosScreen(ProdutosEstado(produtos = ordenar(ProdutosFalsos.lista)), {}, {}, {}) }
}

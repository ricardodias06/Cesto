package pt.umaia.cesto.ui.produtos

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import pt.umaia.cesto.data.ProdutosFalsos
import pt.umaia.cesto.data.model.Produto
import pt.umaia.cesto.ui.BarraNavegacao
import pt.umaia.cesto.ui.BotaoIcone
import pt.umaia.cesto.ui.BotaoTexto
import pt.umaia.cesto.ui.Campo
import pt.umaia.cesto.ui.Ecra
import pt.umaia.cesto.ui.Grupo
import pt.umaia.cesto.ui.Icones
import pt.umaia.cesto.ui.Linha
import pt.umaia.cesto.ui.Mensagem
import pt.umaia.cesto.ui.Preco
import pt.umaia.cesto.ui.Risco
import pt.umaia.cesto.ui.Separador
import pt.umaia.cesto.ui.etiqueta
import pt.umaia.cesto.ui.theme.CestoTheme
import pt.umaia.cesto.ui.theme.Letra
import pt.umaia.cesto.util.formatarPreco

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProdutosScreen(
    estado: ProdutosEstado,
    onFiltro: (String) -> Unit,
    onProdutoClick: (Produto) -> Unit,
    onLista: () -> Unit,
    onProcura: (String) -> Unit = {},
    onJuntar: (String) -> Unit = {},
) {
    val aProcurar = estado.procura.isNotBlank()
    BackHandler(estado.procura.isNotEmpty()) { onProcura("") }
    Ecra(Modifier.imePadding()) {
        Text("Produtos", Modifier.padding(start = 20.dp, top = 14.dp), style = Letra.titulo)
        Box(Modifier.padding(horizontal = 20.dp)) {
            Campo(
                rotulo = "Procurar",
                valor = estado.procura,
                onChange = onProcura,
                exemplo = if (estado.podeJuntar) "Procurar ou escrever um artigo" else "Procurar um produto",
                teclado = KeyboardOptions(imeAction = ImeAction.Search),
                mostrarRotulo = false,
                estilo = Letra.nome.copy(fontWeight = FontWeight.Normal),
                depois = {
                    if (estado.procura.isNotEmpty()) BotaoIcone(Icones.Fechar, "Limpar", { onProcura("") })
                },
            )
        }
        if (!aProcurar) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                items(estado.filtros) { filtro ->
                    Separador(filtro, filtro == estado.filtro, onClick = { onFiltro(filtro) })
                }
            }
            Risco()
        }

        Box(Modifier.weight(1f).fillMaxSize()) {
            when {
                aProcurar -> Achados(estado, onProdutoClick, onJuntar)
                estado.aCarregar -> Text("A carregar produtos…", Modifier.padding(20.dp, 28.dp))
                estado.erro != null -> Box(Modifier.padding(horizontal = 20.dp)) {
                    Mensagem(estado.erro, "Verifica a ligação à internet. A app volta a tentar sozinha.")
                }
                else -> ListaDeProdutos(estado, onProdutoClick)
            }
        }

        if (!WindowInsets.isImeVisible) BarraNavegacao(naLista = false, onLista = onLista)
    }
}

// primeiro o que já existe, para não se juntar o mesmo duas vezes
@Composable
private fun Achados(estado: ProdutosEstado, onProdutoClick: (Produto) -> Unit, onJuntar: (String) -> Unit) {
    val novo = estado.novo
    LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
        items(estado.achados, key = { it.id }) { LinhaProduto(it) { onProdutoClick(it) } }
        if (novo != null) item {
            Linha(
                nome = "“$novo”",
                modifier = Modifier.clickable { onJuntar(novo) },
                notas = {
                    Text(if (estado.achados.isEmpty()) "Não está nos produtos" else "Outro artigo, com este nome", style = Letra.nota)
                },
                depois = { BotaoTexto("Juntar", { onJuntar(novo) }) },
            )
        } else if (estado.achados.isEmpty()) item {
            Text("Nenhum produto com esse nome.", Modifier.padding(20.dp, 16.dp))
        }
    }
}

@Composable
private fun ListaDeProdutos(estado: ProdutosEstado, onProdutoClick: (Produto) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
        estado.grupos.forEach { (categoria, produtos) ->
            // com uma categoria escolhida, o filtro já diz o nome dela
            if (categoria != estado.filtro) item(key = categoria) { Grupo(categoria) }
            items(produtos, key = { it.id }) { LinhaProduto(it) { onProdutoClick(it) } }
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
            val fundo = if (produto.emPromocao) Modifier.etiqueta() else Modifier
            if (produto.preco > 0) Preco(formatarPreco(produto.preco), fundo)
        },
    )
}

@Preview(name = "Produtos", widthDp = 412, heightDp = 917)
@Composable
private fun ProdutosPreview() {
    CestoTheme { ProdutosScreen(ProdutosEstado(produtos = ordenar(ProdutosFalsos.lista)), {}, {}, {}) }
}

@Preview(name = "Produtos, a procurar", widthDp = 412, heightDp = 917)
@Composable
private fun ProcuraPreview() {
    val estado = ProdutosEstado(produtos = ProdutosFalsos.lista, procura = "leite", podeJuntar = true)
    CestoTheme { ProdutosScreen(estado, {}, {}, {}) }
}

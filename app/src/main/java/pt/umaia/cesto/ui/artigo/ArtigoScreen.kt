package pt.umaia.cesto.ui.artigo

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import pt.umaia.cesto.data.LETRAS_DO_NOME
import pt.umaia.cesto.ui.Botao
import pt.umaia.cesto.ui.Campo
import pt.umaia.cesto.ui.Ecra
import pt.umaia.cesto.ui.Icones
import pt.umaia.cesto.ui.Linha
import pt.umaia.cesto.ui.LinhaMudar
import pt.umaia.cesto.ui.Quantidade
import pt.umaia.cesto.ui.Risco
import pt.umaia.cesto.ui.Rodape
import pt.umaia.cesto.ui.Topo
import pt.umaia.cesto.ui.theme.CestoColors
import pt.umaia.cesto.ui.theme.CestoTheme
import pt.umaia.cesto.ui.theme.Letra
import pt.umaia.cesto.util.formatarPreco

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ArtigoScreen(
    estado: ArtigoEstado,
    onVoltar: () -> Unit,
    onNomeChange: (String) -> Unit,
    onPrecoChange: (String) -> Unit,
    onDiminuir: () -> Unit,
    onAumentar: () -> Unit,
    onGuardar: () -> Unit,
    onCategoria: (String) -> Unit,
) {
    var aEscolher by rememberSaveable { mutableStateOf(false) }
    if (aEscolher) {
        EscolherCategoria(estado, onVoltar = { aEscolher = false }) {
            onCategoria(it)
            aEscolher = false
        }
        return
    }
    // deitado e com o teclado aberto só cabe o campo
    val semEspaco = WindowInsets.isImeVisible && LocalConfiguration.current.screenHeightDp < 480
    Ecra(Modifier.imePadding()) {
        Topo(if (estado.mudar) "Mudar artigo" else "Artigo novo", onVoltar)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Column(Modifier.padding(20.dp, 12.dp), Arrangement.spacedBy(22.dp)) {
                if (estado.vosso) {
                    Campo(
                        rotulo = "Nome",
                        valor = estado.nome,
                        onChange = onNomeChange,
                        exemplo = "Ex.: Fraldas",
                        teclado = KeyboardOptions(KeyboardCapitalization.Sentences, imeAction = ImeAction.Next),
                        ajuda = "Até $LETRAS_DO_NOME letras.",
                        erro = estado.erroNome,
                    )
                } else {
                    Text(estado.nome, style = Letra.titulo)
                }
                if (estado.pronto) {
                    Campo(
                        rotulo = if (estado.vosso) "Preço de cada (opcional)" else "Preço de cada",
                        valor = estado.preco,
                        onChange = onPrecoChange,
                        exemplo = "Ex.: 2,49",
                        teclado = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                        ajuda = ajudaDoPreco(estado),
                        erro = estado.erroPreco,
                    )
                }
            }
            if (estado.pronto) {
                Risco()
                LinhaMudar("Categoria", estado.categoria, { aEscolher = true })
            }
        }
        if (estado.pronto && !semEspaco) {
            Rodape {
                Quantidade(estado.quantidade, estado.total, onDiminuir, onAumentar)
                Botao(if (estado.mudar) "Guardar" else "Adicionar à lista", onGuardar)
            }
        }
    }
}

@Composable
private fun EscolherCategoria(estado: ArtigoEstado, onVoltar: () -> Unit, onEscolher: (String) -> Unit) {
    BackHandler(onBack = onVoltar)
    Ecra(Modifier.navigationBarsPadding()) {
        Topo("Categoria", onVoltar)
        Column(Modifier.verticalScroll(rememberScrollState())) {
            Text(
                text = "Onde encontras “${estado.nome}” na loja? Só muda no teu telemóvel.",
                color = CestoColors.TintaClara,
                modifier = Modifier.padding(20.dp, 8.dp),
            )
            Risco(forte = true)
            estado.categorias.forEach { categoria ->
                val escolhida = categoria == estado.categoria
                Linha(
                    nome = categoria,
                    modifier = Modifier.selectable(escolhida, role = Role.RadioButton) { onEscolher(categoria) },
                    depois = { if (escolhida) Icon(Icones.Visto, null, Modifier.size(22.dp), tint = CestoColors.Tinta) },
                )
            }
        }
    }
}

private fun ajudaDoPreco(estado: ArtigoEstado): String? = when {
    estado.vosso -> "Sem preço, o artigo não conta para o total."
    estado.precoNoCatalogo == null -> null
    else -> "No catálogo são ${formatarPreco(estado.precoNoCatalogo)}. O preço novo só vale nesta lista."
}

@Preview(name = "Artigo novo", widthDp = 412, heightDp = 917)
@Composable
private fun ArtigoNovoPreview() {
    CestoTheme { ArtigoScreen(ArtigoEstado("Fraldas", "8,99", 2), {}, {}, {}, {}, {}, {}, {}) }
}

@Preview(name = "Mudar artigo", widthDp = 412, heightDp = 917)
@Composable
private fun MudarArtigoPreview() {
    val estado = ArtigoEstado("Leite Meio-Gordo 1L", "0,95", 4, mudar = true, vosso = false, precoNoCatalogo = 0.89)
    CestoTheme { ArtigoScreen(estado, {}, {}, {}, {}, {}, {}, {}) }
}

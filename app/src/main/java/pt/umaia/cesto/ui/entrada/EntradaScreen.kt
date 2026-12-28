package pt.umaia.cesto.ui.entrada

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pt.umaia.cesto.ui.Botao
import pt.umaia.cesto.ui.Campo
import pt.umaia.cesto.ui.Ecra
import pt.umaia.cesto.ui.TextoErro
import pt.umaia.cesto.ui.theme.CestoColors
import pt.umaia.cesto.ui.theme.CestoTheme
import pt.umaia.cesto.ui.theme.Letra

@Composable
fun EntradaScreen(
    estado: EntradaEstado,
    onNomeChange: (String) -> Unit,
    onCodigoChange: (String) -> Unit,
    onCriar: () -> Unit,
    onEntrar: () -> Unit,
    onTrocarAbordagem: () -> Unit,
) {
    Ecra {
        Column(
            modifier = Modifier
                .imePadding()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(start = 24.dp, top = 64.dp, end = 24.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Marca(onTrocarAbordagem)
            // ainda a ver se já há uma lista guardada
            if (!estado.aVerificar) {
                Campo(
                    rotulo = "O teu nome",
                    valor = estado.nome,
                    onChange = onNomeChange,
                    exemplo = "Ex.: Pessoa 1",
                    teclado = KeyboardOptions(KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                    erro = estado.erro.takeIf { estado.campoComErro == CampoEntrada.NOME },
                    ativo = !estado.aTrabalhar,
                )
                Botao(
                    texto = if (estado.aTrabalhar && !estado.aEntrar) "A criar a lista…" else "Criar lista nova",
                    onClick = onCriar,
                    ativo = !estado.aTrabalhar,
                )

                Column(Modifier.padding(top = 36.dp)) {
                    Text("Já tens um código?", style = Letra.subtitulo)
                    Text("Entra na lista de outra pessoa.", color = CestoColors.TintaClara)
                }
                Campo(
                    rotulo = "Código da lista",
                    valor = estado.codigo,
                    onChange = onCodigoChange,
                    exemplo = "K7MP2Q",
                    teclado = KeyboardOptions(KeyboardCapitalization.Characters, imeAction = ImeAction.Done),
                    ajuda = "Podes colar a mensagem do convite inteira.",
                    erro = estado.erro.takeIf { estado.campoComErro == CampoEntrada.CODIGO },
                    ativo = !estado.aTrabalhar,
                    estilo = Letra.nome.copy(fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = 5.sp),
                )
                Botao(
                    texto = if (estado.aTrabalhar && estado.aEntrar) "A entrar…" else "Entrar na lista",
                    onClick = onEntrar,
                    principal = false,
                    ativo = !estado.aTrabalhar,
                )
                if (estado.erro != null && estado.campoComErro == null) TextoErro(estado.erro)
            }
        }
    }
}

@Composable
private fun Marca(onTrocarAbordagem: () -> Unit) {
    Column(Modifier.padding(bottom = 20.dp)) {
        Text(
            text = "Cesto",
            style = Letra.marca,
            letterSpacing = (-2).sp,
            // carregar muito tempo troca entre a abordagem a e a b
            modifier = Modifier.pointerInput(onTrocarAbordagem) {
                detectTapGestures(onLongPress = { onTrocarAbordagem() })
            },
        )
        Text("Lista de compras partilhada", style = Letra.nome, color = CestoColors.TintaClara)
    }
}

@Preview(name = "Entrada", widthDp = 412, heightDp = 917)
@Composable
private fun EntradaPreview() {
    CestoTheme { EntradaScreen(EntradaEstado(), {}, {}, {}, {}, {}) }
}

@Preview(name = "Entrada, com erro", widthDp = 412, heightDp = 917)
@Composable
private fun EntradaErroPreview() {
    val estado = EntradaEstado(erro = "Escreve o teu nome primeiro.", campoComErro = CampoEntrada.NOME)
    CestoTheme { EntradaScreen(estado, {}, {}, {}, {}, {}) }
}

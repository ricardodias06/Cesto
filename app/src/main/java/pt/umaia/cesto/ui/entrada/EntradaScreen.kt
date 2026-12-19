package pt.umaia.cesto.ui.entrada

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pt.umaia.cesto.ui.Centro
import pt.umaia.cesto.ui.Icones
import pt.umaia.cesto.ui.theme.CestoColors
import pt.umaia.cesto.ui.theme.CestoTheme

@Composable
fun EntradaScreen(
    estado: EntradaEstado,
    onNomeChange: (String) -> Unit,
    onCodigoChange: (String) -> Unit,
    onCriar: () -> Unit,
    onEntrar: () -> Unit,
    onTrocarAbordagem: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (estado.aVerificar) {
        Box(modifier.fillMaxSize().background(CestoColors.Background)) {
            Centro { CircularProgressIndicator(color = CestoColors.Primary) }
        }
        return
    }

    val erroNoNome = estado.erro != null && estado.campoComErro == CampoEntrada.NOME
    val erroNoCodigo = estado.erro != null && estado.campoComErro == CampoEntrada.CODIGO
    val erroGeral = estado.erro != null && estado.campoComErro == null

    BoxWithConstraints(
        modifier
            .fillMaxSize()
            .background(CestoColors.Background)
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(36.dp, Alignment.CenterVertically),
        ) {
            Marca(onTrocarAbordagem)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CampoTexto(
                    rotulo = "O teu nome",
                    valor = estado.nome,
                    aoMudar = onNomeChange,
                    exemplo = "Ex.: Pessoa 1",
                    comErro = erroNoNome,
                    ativo = !estado.aTrabalhar,
                )
                if (erroNoNome) CaixaErro(estado.erro.orEmpty())
                Button(
                    onClick = onCriar,
                    enabled = !estado.aTrabalhar,
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CestoColors.Primary,
                        contentColor = CestoColors.OnPrimary,
                    ),
                    contentPadding = PaddingValues(horizontal = 24.dp),
                ) {
                    Icon(Icones.Mais, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Criar lista nova", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }
            }

            Divisor()

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Já tens um código? Entra na lista de outra pessoa.",
                    color = CestoColors.Label,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
                CampoTexto(
                    rotulo = "Código da lista",
                    valor = estado.codigo,
                    aoMudar = onCodigoChange,
                    exemplo = "K7MP2Q",
                    comErro = erroNoCodigo,
                    ativo = !estado.aTrabalhar,
                    codigo = true,
                )
                if (erroNoCodigo) CaixaErro(estado.erro.orEmpty())
                OutlinedButton(
                    onClick = onEntrar,
                    enabled = !estado.aTrabalhar,
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(26.dp),
                    border = BorderStroke(1.dp, CestoColors.Border),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CestoColors.Primary),
                ) {
                    Text("Entrar na lista", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }
                if (erroGeral) {
                    Spacer(Modifier.height(8.dp))
                    CaixaErro(estado.erro.orEmpty())
                }
                if (estado.aTrabalhar) {
                    CircularProgressIndicator(
                        color = CestoColors.Primary,
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .size(28.dp)
                            .align(Alignment.CenterHorizontally),
                    )
                }
            }
        }
    }
}

@Composable
private fun Marca(aoCarregarMuito: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .background(CestoColors.Selecionado, RoundedCornerShape(28.dp))
                .pointerInput(aoCarregarMuito) { detectTapGestures(onLongPress = { aoCarregarMuito() }) },
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icones.Cesto, contentDescription = null, tint = CestoColors.Primary, modifier = Modifier.size(48.dp))
        }
        Text(
            text = "Cesto",
            color = CestoColors.Text,
            fontSize = 36.sp,
            lineHeight = 44.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.5).sp,
        )
        Text(
            text = "Lista de compras partilhada",
            color = CestoColors.SecondaryText,
            fontSize = 16.sp,
            lineHeight = 24.sp,
        )
    }
}

@Composable
private fun Divisor() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.weight(1f).height(1.dp).background(CestoColors.Divider))
        Text("ou", color = CestoColors.SecondaryText, fontSize = 14.sp, lineHeight = 20.sp)
        Box(Modifier.weight(1f).height(1.dp).background(CestoColors.Divider))
    }
}

@Composable
private fun CampoTexto(
    rotulo: String,
    valor: String,
    aoMudar: (String) -> Unit,
    exemplo: String,
    comErro: Boolean,
    ativo: Boolean,
    codigo: Boolean = false,
) {
    val interacao = remember { MutableInteractionSource() }
    val focado by interacao.collectIsFocusedAsState()
    val estilo = if (codigo) {
        TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Medium,
            fontSize = 20.sp,
            lineHeight = 28.sp,
            letterSpacing = 4.sp,
        )
    } else {
        TextStyle(fontSize = 16.sp, lineHeight = 24.sp)
    }
    val corContorno = when {
        comErro -> CestoColors.Erro
        focado -> CestoColors.Primary
        else -> CestoColors.Border
    }
    val larguraContorno = if (comErro || focado) 2.dp else 1.dp
    val forma = RoundedCornerShape(12.dp)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = rotulo,
            color = if (comErro) CestoColors.Erro else CestoColors.Label,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Medium,
        )
        BasicTextField(
            value = valor,
            onValueChange = aoMudar,
            enabled = ativo,
            singleLine = true,
            textStyle = estilo.copy(color = CestoColors.Text),
            cursorBrush = SolidColor(CestoColors.Primary),
            interactionSource = interacao,
            keyboardOptions = KeyboardOptions(
                capitalization = if (codigo) KeyboardCapitalization.Characters else KeyboardCapitalization.Words,
                imeAction = ImeAction.Done,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .semantics { contentDescription = rotulo },
            decorationBox = { campo ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(CestoColors.Surface, forma)
                        .border(larguraContorno, corContorno, forma)
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (valor.isEmpty()) Text(exemplo, style = estilo.copy(color = CestoColors.Placeholder))
                    campo()
                }
            },
        )
    }
}

@Composable
private fun CaixaErro(mensagem: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CestoColors.ErroFundo, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(Icones.Alerta, contentDescription = null, tint = CestoColors.ErroTexto, modifier = Modifier.size(18.dp))
        Text(mensagem, color = CestoColors.ErroTexto, fontSize = 14.sp, lineHeight = 20.sp)
    }
}

@Preview(name = "Entrada", showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun EntradaPreview() {
    CestoTheme {
        EntradaScreen(EntradaEstado(), {}, {}, {}, {}, {})
    }
}

@Preview(name = "Entrada — erro", showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun EntradaErroPreview() {
    CestoTheme {
        EntradaScreen(
            EntradaEstado(erro = "Escreve o teu nome primeiro.", campoComErro = CampoEntrada.NOME),
            {}, {}, {}, {}, {},
        )
    }
}
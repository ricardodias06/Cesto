package pt.umaia.cesto.ui.sms

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pt.umaia.cesto.ui.Icones
import pt.umaia.cesto.ui.theme.CestoColors
import pt.umaia.cesto.ui.theme.CestoTheme

private val passos = listOf(
    "Abre Definições → Apps → Cesto.",
    "Toca nos três pontos, no canto de cima, e escolhe “Permitir definições restritas”.",
    "Confirma com o PIN do telemóvel.",
    "Volta à Cesto e toca em “Permitir” quando ela pedir para enviar SMS.",
)

@Composable
fun GuiaSmsScreen(
    estado: GuiaSmsEstado,
    onNumeroChange: (String) -> Unit,
    onContinuar: () -> Unit,
    onDesligar: () -> Unit,
    onVoltar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxSize()
            .background(CestoColors.Background)
            .statusBarsPadding()
            .imePadding()
    ) {
        BarraSuperior(if (estado.permitido) "Envio por SMS" else "Permitir o envio de SMS", onVoltar)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, top = 8.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = if (estado.permitido) "O SMS já está permitido" else "Falta um passo para o SMS",
                color = CestoColors.Text,
                fontSize = 20.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = if (estado.permitido) {
                    "Sem dados móveis, a Cesto envia as tuas alterações por SMS, a partir do teu telemóvel."
                } else {
                    "Sem dados móveis, a Cesto envia as tuas alterações por SMS, a partir do teu telemóvel. " +
                        "Como a app foi instalada por .apk, o Android bloqueia esse envio até o permitires. " +
                        "Só tens de fazer isto uma vez."
                },
                color = CestoColors.SecondaryText,
                fontSize = 15.sp,
                lineHeight = 22.sp,
            )
            CampoNumero(estado.numero, estado.erroNumero, onNumeroChange)
            if (!estado.permitido) {
                Passos()
                if (estado.erroPermissao != null) {
                    Text(estado.erroPermissao, color = CestoColors.ErroTexto, fontSize = 14.sp, lineHeight = 20.sp)
                }
                Text(
                    text = "Se preferires não permitir, a Cesto funciona na mesma, só com internet. " +
                        "As alterações ficam com o relógio até voltar a rede.",
                    color = CestoColors.SecondaryText,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
            }
        }

        Rodape(estado, onContinuar, onDesligar)
    }
}

@Composable
private fun BarraSuperior(titulo: String, onVoltar: () -> Unit) {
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
        Text(titulo, color = CestoColors.Text, fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun CampoNumero(numero: String, erro: String?, onNumeroChange: (String) -> Unit) {
    val forma = RoundedCornerShape(12.dp)
    val estilo = TextStyle(fontSize = 16.sp, lineHeight = 24.sp, color = CestoColors.Text)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "O teu número (opcional)",
            color = if (erro != null) CestoColors.Erro else CestoColors.Label,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Medium,
        )
        BasicTextField(
            value = numero,
            onValueChange = onNumeroChange,
            singleLine = true,
            textStyle = estilo,
            cursorBrush = SolidColor(CestoColors.Primary),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .semantics { contentDescription = "O teu número" },
            decorationBox = { campo ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(CestoColors.Surface, forma)
                        .border(1.dp, if (erro != null) CestoColors.Erro else CestoColors.Border, forma)
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (numero.isEmpty()) Text("Ex.: 9xx xxx xxx", style = estilo.copy(color = CestoColors.Placeholder))
                    campo()
                }
            },
        )
        Text(
            text = erro ?: "É para este número que os outros te mandam as alterações. Só o vê quem está na lista.",
            color = if (erro != null) CestoColors.ErroTexto else CestoColors.SecondaryText,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        )
    }
}

@Composable
private fun Passos() {
    val forma = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CestoColors.Surface, forma)
            .border(1.dp, CestoColors.ContornoSuave, forma)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        passos.forEachIndexed { indice, passo ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier.size(28.dp).background(CestoColors.Selecionado, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "${indice + 1}",
                        color = CestoColors.SobreSelecionado,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
                Text(passo, color = CestoColors.Text, fontSize = 15.sp, lineHeight = 22.sp, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun Rodape(estado: GuiaSmsEstado, onContinuar: () -> Unit, onDesligar: () -> Unit) {
    Column(Modifier.background(CestoColors.Surface)) {
        HorizontalDivider(thickness = 1.dp, color = CestoColors.Divider)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 24.dp, top = 16.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Button(
                onClick = onContinuar,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CestoColors.Primary,
                    contentColor = CestoColors.OnPrimary,
                ),
            ) {
                TextoDoBotao(if (estado.permitido) "Guardar" else "Abrir definições")
            }
            OutlinedButton(
                onClick = onDesligar,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(26.dp),
                border = BorderStroke(1.dp, CestoColors.Border),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = CestoColors.Primary),
            ) {
                TextoDoBotao(if (estado.ligado) "Desligar o SMS" else "Agora não")
            }
        }
    }
}

@Composable
private fun TextoDoBotao(texto: String) {
    Text(texto, fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium)
}

@Preview(name = "SMS — guia", showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun GuiaSmsPreview() {
    CestoTheme { GuiaSmsScreen(GuiaSmsEstado(), {}, {}, {}, {}) }
}

@Preview(name = "SMS — ligado", showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun GuiaSmsLigadoPreview() {
    CestoTheme { GuiaSmsScreen(GuiaSmsEstado(permitido = true, ligado = true), {}, {}, {}, {}) }
}

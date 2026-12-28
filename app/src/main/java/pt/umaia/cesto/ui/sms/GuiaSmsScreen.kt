package pt.umaia.cesto.ui.sms

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import pt.umaia.cesto.ui.Botao
import pt.umaia.cesto.ui.Campo
import pt.umaia.cesto.ui.Ecra
import pt.umaia.cesto.ui.Rodape
import pt.umaia.cesto.ui.TextoErro
import pt.umaia.cesto.ui.Topo
import pt.umaia.cesto.ui.theme.CestoColors
import pt.umaia.cesto.ui.theme.CestoTheme
import pt.umaia.cesto.ui.theme.Letra

private const val PARA_QUE_SERVE =
    "Sem dados móveis, a Cesto envia as tuas alterações por SMS, a partir do teu telemóvel. A operadora pode cobrar cada SMS."

private const val PORQUE_BLOQUEIA =
    "Como a app foi instalada por .apk, o Android bloqueia esse envio até o permitires. Só tens de fazer isto uma vez."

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
) {
    Ecra(Modifier.imePadding()) {
        Topo("Envio por SMS", onVoltar)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp, 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = if (estado.permitido) "O SMS já está permitido" else "Falta um passo para o SMS",
                style = Letra.subtitulo,
            )
            Text(if (estado.permitido) PARA_QUE_SERVE else "$PARA_QUE_SERVE $PORQUE_BLOQUEIA")
            Campo(
                rotulo = "O teu número (opcional)",
                valor = estado.numero,
                onChange = onNumeroChange,
                exemplo = "Ex.: 9xx xxx xxx",
                teclado = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done),
                ajuda = "É para este número que os outros te mandam as alterações. Só o vê quem está na lista.",
                erro = estado.erroNumero,
            )
            if (!estado.permitido) {
                passos.forEachIndexed { indice, passo ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("${indice + 1}.", style = Letra.forte)
                        Text(passo)
                    }
                }
                if (estado.erroPermissao != null) TextoErro(estado.erroPermissao)
                Text(
                    text = "Se preferires não permitir, a Cesto funciona na mesma, só com internet. " +
                        "As alterações ficam com o relógio até voltar a rede.",
                    color = CestoColors.TintaClara,
                )
            }
        }

        Rodape {
            Botao(if (estado.permitido) "Guardar" else "Abrir definições", onContinuar)
            Botao(if (estado.ligado) "Desligar o SMS" else "Agora não", onDesligar, principal = false)
        }
    }
}

@Preview(name = "SMS por permitir", widthDp = 412, heightDp = 917)
@Composable
private fun GuiaSmsPreview() {
    CestoTheme { GuiaSmsScreen(GuiaSmsEstado(), {}, {}, {}, {}) }
}

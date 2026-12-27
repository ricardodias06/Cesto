package pt.umaia.cesto.ui.historico

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import pt.umaia.cesto.data.model.Fora
import pt.umaia.cesto.data.model.Gesto
import pt.umaia.cesto.data.model.Historico
import pt.umaia.cesto.data.model.Passo
import pt.umaia.cesto.ui.BotaoTexto
import pt.umaia.cesto.ui.Ecra
import pt.umaia.cesto.ui.Grupo
import pt.umaia.cesto.ui.Linha
import pt.umaia.cesto.ui.Mensagem
import pt.umaia.cesto.ui.Topo
import pt.umaia.cesto.ui.theme.CestoColors
import pt.umaia.cesto.ui.theme.CestoTheme
import pt.umaia.cesto.ui.theme.Letra

@Composable
fun HistoricoScreen(
    historico: Historico?,
    onVoltar: () -> Unit,
    onRepor: (Fora) -> Unit,
    agora: Long = System.currentTimeMillis(),
) {
    Ecra {
        Topo("Histórico", onVoltar)
        when {
            historico == null -> Unit
            historico.passos.isEmpty() -> Box(Modifier.padding(horizontal = 20.dp)) {
                Mensagem(
                    titulo = "Ainda ninguém mexeu nesta lista",
                    texto = "O que cada pessoa juntar, apanhar ou remover fica escrito aqui.",
                )
            }
            else -> LazyColumn(Modifier.navigationBarsPadding(), contentPadding = PaddingValues(bottom = 24.dp)) {
                if (historico.fora.isNotEmpty()) {
                    item { Grupo("Fora da lista") }
                    items(historico.fora, key = { it.produtoId }) { fora ->
                        Linha(
                            nome = "${fora.quantidade} × ${fora.nome}",
                            notas = { Text(textoDeQuemTirou(fora.quem, fora.hora, agora), style = Letra.nota) },
                            depois = { BotaoTexto("Repor", { onRepor(fora) }, descricao = "Repor ${fora.nome}") },
                        )
                    }
                }
                historico.passos.groupBy { textoDoDia(it.hora, agora) }.forEach { (dia, passos) ->
                    item { Grupo(dia) }
                    items(passos, key = { it.id }) { LinhaDoPasso(it) }
                }
            }
        }
    }
}

@Composable
private fun LinhaDoPasso(passo: Passo) {
    Row(Modifier.padding(start = 20.dp, top = 10.dp, end = 20.dp), Arrangement.spacedBy(12.dp)) {
        Text(
            text = textoDaHora(passo.hora),
            // algarismos com a mesma largura, para as frases ficarem alinhadas
            style = Letra.texto.copy(fontFeatureSettings = "tnum"),
            color = CestoColors.TintaClara,
            softWrap = false,
        )
        Text(
            text = buildAnnotatedString {
                append(textoDoGesto(passo.gesto, passo.quem) + " ")
                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append("${passo.quantidade} × ${passo.nome}") }
                passo.depois?.let { append(" " + textoDaMudanca(it)) }
            },
            style = Letra.texto,
        )
    }
}

private const val MEIO_DIA = 1_798_372_800_000

private val historicoFalso = Historico(
    fora = listOf(
        Fora("p05", "Café Moído 250g", "", 3.49, 1, null, MEIO_DIA, listOf("A")),
        Fora("p02", "Ovos Classe M (12)", "", 2.29, 1, "Pessoa 1", MEIO_DIA - 720_000, listOf("B")),
    ),
    passos = listOf(
        Passo("R", Gesto.REMOVEU, null, MEIO_DIA, "Café Moído 250g", 1),
        Passo("M", Gesto.APANHOU, "Pessoa 1", MEIO_DIA - 120_000, "Papel Higiénico (12 rolos)", 1),
        Passo("A", Gesto.JUNTOU, null, MEIO_DIA - 86_400_000, "Café Moído 250g", 1),
    ),
)

@Preview(name = "Histórico", widthDp = 412, heightDp = 917)
@Composable
private fun HistoricoPreview() {
    CestoTheme { HistoricoScreen(historicoFalso, {}, {}, agora = MEIO_DIA) }
}

@Preview(name = "Histórico vazio", widthDp = 412, heightDp = 917)
@Composable
private fun HistoricoVazioPreview() {
    CestoTheme { HistoricoScreen(Historico(), {}, {}) }
}

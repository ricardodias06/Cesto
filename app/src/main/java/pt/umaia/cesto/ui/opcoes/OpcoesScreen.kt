package pt.umaia.cesto.ui.opcoes

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import pt.umaia.cesto.ui.Aviso
import pt.umaia.cesto.ui.Botao
import pt.umaia.cesto.ui.BotaoTexto
import pt.umaia.cesto.ui.Ecra
import pt.umaia.cesto.ui.Grupo
import pt.umaia.cesto.ui.Linha
import pt.umaia.cesto.ui.LinhaMudar
import pt.umaia.cesto.ui.Risco
import pt.umaia.cesto.ui.Topo
import pt.umaia.cesto.ui.theme.CestoColors
import pt.umaia.cesto.ui.theme.CestoTheme

@Composable
fun OpcoesScreen(
    estado: OpcoesEstado,
    onVoltar: () -> Unit,
    onConvidar: () -> Unit,
    onOrdem: () -> Unit,
    onSms: () -> Unit,
    onSair: () -> Unit,
) {
    var aSair by rememberSaveable { mutableStateOf(false) }
    Ecra(Modifier.navigationBarsPadding()) {
        Topo("Opções da lista", onVoltar)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            // a app não apaga quem sai, por isso não diz "quem está"
            Grupo("Quem entrou com este código")
            Linha(estado.nome, depois = { Text("Tu", color = CestoColors.TintaClara) })
            estado.outros.forEach { Linha(it) }
            Column(Modifier.padding(20.dp)) { Botao("Convidar alguém", onConvidar, principal = false) }

            Grupo("Neste telemóvel")
            LinhaMudar("Ordem das categorias", "Pela ordem da tua loja", onOrdem)
            if (estado.temSms) {
                LinhaMudar(
                    nome = "Envio por SMS",
                    nota = "Quando não há dados móveis",
                    onMudar = onSms,
                    valor = if (estado.smsLigado) "Ligado" else "Desligado",
                )
            }
            Column(Modifier.padding(20.dp, 16.dp)) { BotaoTexto("Sair da lista", { aSair = true }) }
        }
        if (aSair) {
            Risco(forte = true)
            Aviso(
                texto = "Para voltares a entrar, precisas deste código. Guarda-o antes de sair.",
                titulo = "Sair da lista ${estado.codigo}?",
                decisao = true,
            ) {
                BotaoTexto("Sair da lista", onSair, noAviso = true)
                BotaoTexto("Ficar", { aSair = false }, noAviso = true)
            }
        }
    }
}

@Preview(name = "Opções da lista", widthDp = 412, heightDp = 917)
@Composable
private fun OpcoesPreview() {
    val estado = OpcoesEstado("K7MP2Q", "Pessoa 2", listOf("Pessoa 1"), temSms = true)
    CestoTheme { OpcoesScreen(estado, {}, {}, {}, {}, {}) }
}

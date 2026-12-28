package pt.umaia.cesto.ui.opcoes

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import pt.umaia.cesto.data.CATEGORIAS
import pt.umaia.cesto.ui.BotaoIcone
import pt.umaia.cesto.ui.Ecra
import pt.umaia.cesto.ui.Icones
import pt.umaia.cesto.ui.Linha
import pt.umaia.cesto.ui.Risco
import pt.umaia.cesto.ui.Topo
import pt.umaia.cesto.ui.theme.CestoColors
import pt.umaia.cesto.ui.theme.CestoTheme

@Composable
fun OrdemScreen(ordem: List<String>, onVoltar: () -> Unit, onMover: (String, Int) -> Unit) {
    Ecra(Modifier.navigationBarsPadding()) {
        Topo("Ordem das categorias", onVoltar)
        Column(Modifier.verticalScroll(rememberScrollState())) {
            Text(
                text = "Põe-nas pela ordem em que passas por elas na loja. Só muda no teu telemóvel.",
                color = CestoColors.TintaClara,
                modifier = Modifier.padding(20.dp, 8.dp),
            )
            Risco(forte = true)
            ordem.forEach { categoria ->
                key(categoria) {
                    Linha(categoria, depois = {
                        BotaoIcone(Icones.Cima, "Subir $categoria", { onMover(categoria, -1) }, contorno = true, ativo = categoria != ordem.first())
                        BotaoIcone(
                            icone = Icones.Baixo,
                            descricao = "Descer $categoria",
                            onClick = { onMover(categoria, 1) },
                            modifier = Modifier.padding(start = 8.dp),
                            contorno = true,
                            ativo = categoria != ordem.last(),
                        )
                    })
                }
            }
        }
    }
}

@Preview(name = "Ordem das categorias", widthDp = 412, heightDp = 917)
@Composable
private fun OrdemPreview() {
    CestoTheme { OrdemScreen(CATEGORIAS, {}, { _, _ -> }) }
}

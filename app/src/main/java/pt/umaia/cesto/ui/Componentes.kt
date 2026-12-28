package pt.umaia.cesto.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pt.umaia.cesto.ui.theme.CestoColors
import pt.umaia.cesto.ui.theme.CestoTheme
import pt.umaia.cesto.ui.theme.Letra
import pt.umaia.cesto.util.formatarPreco

private val canto = RoundedCornerShape(4.dp)

@Composable
fun Ecra(modifier: Modifier = Modifier, conteudo: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxSize().background(CestoColors.Papel).statusBarsPadding(), content = conteudo)
}

@Composable
fun Topo(titulo: String, onVoltar: () -> Unit) {
    Row(Modifier.padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        BotaoIcone(Icones.Voltar, "Voltar", onVoltar)
        Text(titulo, style = Letra.titulo)
    }
}

// linha fina entre produtos, linha forte entre zonas
@Composable
fun Risco(forte: Boolean = false) {
    HorizontalDivider(
        thickness = if (forte) 1.5.dp else 1.dp,
        color = if (forte) CestoColors.Tinta else CestoColors.Linha,
    )
}

@Composable
fun Rodape(conteudo: @Composable ColumnScope.() -> Unit) {
    Risco(forte = true)
    Column(
        modifier = Modifier.navigationBarsPadding().padding(20.dp, 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        content = conteudo,
    )
}

// verde na ação principal, contorno na outra
@Composable
fun Botao(texto: String, onClick: () -> Unit, principal: Boolean = true, ativo: Boolean = true) {
    val fundo = when {
        !ativo -> CestoColors.Sombra
        principal -> CestoColors.Verde
        else -> CestoColors.Papel
    }
    val cor = when {
        !ativo -> CestoColors.TintaClara
        principal -> CestoColors.Papel
        else -> CestoColors.Tinta
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(canto)
            .background(fundo)
            .border(1.5.dp, if (ativo && !principal) CestoColors.Tinta else fundo, canto)
            .clickable(enabled = ativo, role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(texto, style = Letra.nome, color = cor, fontWeight = FontWeight.SemiBold)
    }
}

// ação pequena: verde no papel, sublinhada dentro de um aviso
@Composable
fun BotaoTexto(texto: String, onClick: () -> Unit, noAviso: Boolean = false, descricao: String = texto) {
    Text(
        text = texto,
        style = Letra.forte,
        color = if (noAviso) CestoColors.Tinta else CestoColors.Verde,
        textDecoration = if (noAviso) TextDecoration.Underline else null,
        modifier = Modifier
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = descricao }
            .padding(vertical = 4.dp),
    )
}

@Composable
fun BotaoIcone(
    icone: ImageVector,
    descricao: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contorno: Boolean = false,
    ativo: Boolean = true,
) {
    val borda = if (ativo) CestoColors.Tinta else CestoColors.Linha
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(canto)
            .then(if (contorno) Modifier.border(1.5.dp, borda, canto) else Modifier)
            .clickable(enabled = ativo, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icone, descricao, Modifier.size(22.dp), tint = if (ativo) CestoColors.Tinta else CestoColors.Contorno)
    }
}

@Composable
fun Campo(
    rotulo: String,
    valor: String,
    onChange: (String) -> Unit,
    exemplo: String,
    teclado: KeyboardOptions,
    ajuda: String? = null,
    erro: String? = null,
    ativo: Boolean = true,
    mostrarRotulo: Boolean = true,
    depois: @Composable () -> Unit = {},
    estilo: TextStyle = Letra.nome.copy(fontSize = 18.sp, lineHeight = 28.sp, fontWeight = FontWeight.Normal),
) {
    val toque = remember { MutableInteractionSource() }
    val focado by toque.collectIsFocusedAsState()
    Column {
        if (mostrarRotulo) Text(rotulo, style = Letra.nota, color = CestoColors.Tinta, fontWeight = FontWeight.SemiBold)
        BasicTextField(
            value = valor,
            onValueChange = onChange,
            enabled = ativo,
            singleLine = true,
            textStyle = estilo,
            cursorBrush = SolidColor(CestoColors.Verde),
            interactionSource = toque,
            keyboardOptions = teclado,
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = rotulo },
            decorationBox = { texto ->
                Row(Modifier.heightIn(min = 46.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) {
                        if (valor.isEmpty()) Text(exemplo, style = estilo, color = CestoColors.Contorno)
                        texto()
                    }
                    depois()
                }
            },
        )
        HorizontalDivider(
            thickness = if (erro != null || focado) 2.5.dp else 1.5.dp,
            color = when {
                erro != null -> CestoColors.Erro
                focado -> CestoColors.Verde
                else -> CestoColors.Contorno
            },
        )
        if (erro != null) TextoErro(erro) else if (ajuda != null) {
            Text(ajuda, Modifier.padding(top = 6.dp), style = Letra.nota)
        }
    }
}

@Composable
fun TextoErro(texto: String) {
    Text(
        text = texto,
        style = Letra.nota,
        color = CestoColors.Erro,
        fontWeight = FontWeight.SemiBold,
        // o leitor de ecrã lê o erro assim que aparece
        modifier = Modifier.padding(top = 6.dp).semantics { liveRegion = LiveRegionMode.Polite },
    )
}

@Composable
fun Grupo(titulo: String, nota: String? = null) {
    Column(Modifier.padding(horizontal = 20.dp)) {
        Row(Modifier.padding(top = 20.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(titulo, Modifier.weight(1f), style = Letra.forte)
            if (nota != null) Text(nota, style = Letra.nota)
        }
        Risco(forte = true)
    }
}

@Composable
fun Linha(
    nome: String,
    modifier: Modifier = Modifier,
    riscado: Boolean = false,
    quantos: Int? = null,
    mudavel: Boolean = false,
    antes: @Composable RowScope.() -> Unit = {},
    notas: @Composable ColumnScope.() -> Unit = {},
    depois: @Composable RowScope.() -> Unit = {},
) {
    Column(modifier.padding(horizontal = 20.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            antes()
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = buildAnnotatedString {
                        // verde porque se toca para mudar
                        val estilo = if (mudavel && !riscado) SpanStyle(CestoColors.Verde, fontWeight = FontWeight.SemiBold) else SpanStyle()
                        if (quantos != null) withStyle(estilo) { append("$quantos × ") }
                        append(nome)
                    },
                    style = Letra.nome,
                    color = if (riscado) CestoColors.TintaClara else CestoColors.Tinta,
                    textDecoration = if (riscado) TextDecoration.LineThrough else null,
                )
                notas()
            }
            depois()
        }
        Risco()
    }
}

// toca-se em qualquer sítio da linha
@Composable
fun LinhaMudar(nome: String, nota: String, onMudar: () -> Unit, valor: String? = null) {
    Linha(
        nome = nome,
        modifier = Modifier.clickable(role = Role.Button, onClick = onMudar),
        notas = { Text(nota, style = Letra.nota) },
        depois = {
            if (valor != null) Text(valor, Modifier.padding(end = 14.dp), color = CestoColors.TintaClara)
            Text("Mudar", style = Letra.forte, color = CestoColors.Verde)
        },
    )
}

@Composable
fun Preco(valor: String, modifier: Modifier = Modifier, claro: Boolean = false) {
    Text(
        text = valor,
        style = Letra.nome,
        color = if (claro) CestoColors.TintaClara else CestoColors.Tinta,
        fontWeight = if (claro) FontWeight.Medium else FontWeight.SemiBold,
        softWrap = false,
        modifier = modifier,
    )
}

@Composable
fun Quantidade(quantidade: Int, total: Double?, onDiminuir: () -> Unit, onAumentar: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        BotaoIcone(Icones.Menos, "Diminuir", onDiminuir, contorno = true, ativo = quantidade > 1)
        Text("$quantidade", Modifier.padding(horizontal = 18.dp), style = Letra.titulo)
        BotaoIcone(Icones.Mais, "Aumentar", onAumentar, contorno = true, ativo = quantidade < 99)
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
            Text("Total", style = Letra.nota)
            if (total == null) Text("Sem preço", color = CestoColors.TintaClara)
            else Text(formatarPreco(total), style = Letra.titulo, textAlign = TextAlign.End)
        }
    }
}

// fundo amarelo, como as etiquetas de promoção
fun Modifier.etiqueta() = background(CestoColors.Etiqueta).padding(horizontal = 8.dp, vertical = 1.dp)

// cinzento informa, amarelo pede uma decisão
@Composable
fun Aviso(
    texto: String,
    titulo: String? = null,
    decisao: Boolean = false,
    acoes: (@Composable RowScope.() -> Unit)? = null,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(if (decisao) CestoColors.Etiqueta else CestoColors.Sombra)
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        if (titulo != null) Text(titulo, style = Letra.forte)
        Text(texto, style = Letra.texto.copy(fontSize = 14.sp, lineHeight = 20.sp))
        if (acoes != null) {
            Row(Modifier.padding(top = 6.dp), Arrangement.spacedBy(28.dp), content = acoes)
        }
    }
}

@Composable
fun Mensagem(titulo: String, texto: String) {
    Column(Modifier.padding(top = 28.dp), Arrangement.spacedBy(6.dp)) {
        Text(titulo, style = Letra.subtitulo)
        Text(texto, color = CestoColors.TintaClara)
    }
}

// o escolhido tem um traço: por baixo nos filtros, por cima na navegação
@Composable
fun Separador(
    texto: String,
    escolhido: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tracoEmCima: Boolean = false,
) {
    Text(
        text = texto,
        style = if (escolhido) Letra.forte else Letra.texto,
        color = if (escolhido) CestoColors.Tinta else CestoColors.TintaClara,
        textAlign = TextAlign.Center,
        modifier = modifier
            .selectable(selected = escolhido, role = Role.Tab, onClick = onClick)
            .drawBehind {
                val altura = 3.dp.toPx()
                val y = if (tracoEmCima) 0f else size.height - altura
                if (escolhido) drawRect(CestoColors.Tinta, Offset(0f, y), Size(size.width, altura))
            }
            .padding(vertical = 14.dp),
    )
}

@Composable
fun BarraNavegacao(naLista: Boolean, onProdutos: () -> Unit = {}, onLista: () -> Unit = {}) {
    Risco()
    Row(Modifier.navigationBarsPadding()) {
        Separador("Produtos", !naLista, onProdutos, Modifier.weight(1f), tracoEmCima = true)
        Separador("Lista", naLista, onLista, Modifier.weight(1f), tracoEmCima = true)
    }
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun PecasPreview() {
    CestoTheme {
        Column(Modifier.padding(vertical = 20.dp), Arrangement.spacedBy(12.dp)) {
            Topo("Produto", {})
            Grupo("Mercearia")
            Linha("Arroz Carolino 1kg", depois = { Preco("1,29 €", Modifier.etiqueta()) })
            Linha("Leite Meio-Gordo 1L", riscado = true, quantos = 2, depois = { Preco("1,78 €", claro = true) })
            Aviso("Pede uma decisão.", "A dobrar", decisao = true) { BotaoTexto("Tiro o meu", {}, noAviso = true) }
            Botao("Criar lista nova", {})
            Botao("Entrar na lista", {}, principal = false)
        }
    }
}

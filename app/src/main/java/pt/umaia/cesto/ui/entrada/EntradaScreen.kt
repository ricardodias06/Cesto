package pt.umaia.cesto.ui.entrada

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pt.umaia.cesto.ui.Centro

private object CestoColors {
    val Background = Color(0xFFF6F7F2)
    val Primary = Color(0xFF2E6B3A)
    val LogoBackground = Color(0xFFCDEBC9)
    val Text = Color(0xFF1B1D18)
    val SecondaryText = Color(0xFF5A6156)
    val Label = Color(0xFF3F453C)
    val Placeholder = Color(0xFFA9AEA3)
    val Border = Color(0xFF7B8374)
    val Divider = Color(0xFFE3E6DC)
}

@Composable
fun EntradaScreen(
    estado: EntradaEstado,
    onNomeChange: (String) -> Unit,
    onCodigoChange: (String) -> Unit,
    onCriar: () -> Unit,
    onEntrar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (estado.aVerificar) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(CestoColors.Background)
        ) {
            Centro {
                CircularProgressIndicator(color = CestoColors.Primary)
            }
        }
        return
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(CestoColors.Background)
            .imePadding()
    ) {
        val availableHeight = maxHeight

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = availableHeight)
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .background(
                        CestoColors.LogoBackground,
                        RoundedCornerShape(28.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                CestoIcon(Modifier.size(48.dp))
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = "Cesto",
                color = CestoColors.Text,
                fontSize = 36.sp,
                lineHeight = 44.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = "Lista de compras partilhada",
                color = CestoColors.SecondaryText,
                fontSize = 16.sp,
                lineHeight = 24.sp
            )

            Spacer(Modifier.height(36.dp))

            CestoTextField(
                label = "O teu nome",
                value = estado.nome,
                onValueChange = onNomeChange,
                placeholder = "Pessoa 1",
                enabled = !estado.aTrabalhar
            )

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = onCriar,
                enabled = !estado.aTrabalhar,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CestoColors.Primary,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 24.dp)
            ) {
                Canvas(Modifier.size(20.dp)) {
                    val stroke = 1.7.dp.toPx()

                    drawLine(
                        Color.White,
                        Offset(size.width / 2, size.height * 0.21f),
                        Offset(size.width / 2, size.height * 0.79f),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        Color.White,
                        Offset(size.width * 0.21f, size.height / 2),
                        Offset(size.width * 0.79f, size.height / 2),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round
                    )
                }

                Spacer(Modifier.width(8.dp))

                Text(
                    text = "Criar lista nova",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.height(36.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = CestoColors.Divider
                )
                Text(
                    text = "ou",
                    color = CestoColors.SecondaryText,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = CestoColors.Divider
                )
            }

            Spacer(Modifier.height(36.dp))

            Text(
                text = "Já tens um código? Entra na lista de outra pessoa.",
                modifier = Modifier.fillMaxWidth(),
                color = CestoColors.Label,
                fontSize = 15.sp,
                lineHeight = 22.sp
            )

            Spacer(Modifier.height(12.dp))

            CestoTextField(
                label = "Código da lista",
                value = estado.codigo,
                onValueChange = onCodigoChange,
                placeholder = "K7MP2Q",
                isCode = true,
                enabled = !estado.aTrabalhar
            )

            Spacer(Modifier.height(12.dp))

            OutlinedButton(
                onClick = onEntrar,
                enabled = !estado.aTrabalhar,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(26.dp),
                border = BorderStroke(1.dp, CestoColors.Border),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = CestoColors.Primary
                )
            ) {
                Text(
                    text = "Entrar na lista",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            if (estado.aTrabalhar) {
                Spacer(Modifier.height(16.dp))
                CircularProgressIndicator(
                    color = CestoColors.Primary,
                    modifier = Modifier.size(28.dp)
                )
            }

            estado.erro?.let { mensagem ->
                Spacer(Modifier.height(16.dp))
                Text(
                    text = mensagem,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun CestoTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    isCode: Boolean = false,
    enabled: Boolean = true,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            color = CestoColors.Label,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Medium
        )

        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = true,
            cursorBrush = SolidColor(CestoColors.Primary),
            keyboardOptions = KeyboardOptions(
                capitalization = if (isCode) {
                    KeyboardCapitalization.Characters
                } else {
                    KeyboardCapitalization.Words
                }
            ),
            textStyle = TextStyle(
                color = CestoColors.Text,
                fontSize = if (isCode) 20.sp else 16.sp,
                lineHeight = if (isCode) 28.sp else 24.sp,
                fontFamily = if (isCode) {
                    FontFamily.Monospace
                } else {
                    FontFamily.Default
                },
                fontWeight = if (isCode) {
                    FontWeight.Medium
                } else {
                    FontWeight.Normal
                },
                letterSpacing = if (isCode) 2.sp else 0.sp
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            decorationBox = { innerTextField ->
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.White,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CestoColors.Border)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                color = CestoColors.Placeholder,
                                fontSize = if (isCode) 20.sp else 16.sp,
                                fontFamily = if (isCode) {
                                    FontFamily.Monospace
                                } else {
                                    FontFamily.Default
                                },
                                fontWeight = FontWeight.Medium,
                                letterSpacing = if (isCode) 2.sp else 0.sp
                            )
                        }
                        innerTextField()
                    }
                }
            }
        )
    }
}

@Composable
private fun CestoIcon(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val scale = size.width / 48f
        val stroke = Stroke(
            width = 3f * scale,
            cap = StrokeCap.Round
        )

        fun point(x: Float, y: Float) = Offset(x * scale, y * scale)

        drawLine(
            color = CestoColors.Primary,
            start = point(6f, 20f),
            end = point(42f, 20f),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round
        )

        val basket = Path().apply {
            moveTo(10f * scale, 20f * scale)
            lineTo(14f * scale, 37f * scale)
            quadraticBezierTo(
                14.5f * scale, 40f * scale,
                18f * scale, 40f * scale
            )
            lineTo(30f * scale, 40f * scale)
            quadraticBezierTo(
                33.5f * scale, 40f * scale,
                34f * scale, 37f * scale
            )
            lineTo(38f * scale, 20f * scale)
        }

        drawPath(basket, CestoColors.Primary, style = stroke)

        listOf(
            point(17f, 20f) to point(23f, 8f),
            point(25f, 8f) to point(31f, 20f),
            point(20f, 27f) to point(20f, 33f),
            point(28f, 27f) to point(28f, 33f)
        ).forEach { (start, end) ->
            drawLine(
                color = CestoColors.Primary,
                start = start,
                end = end,
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun EntradaScreenPreview() {
    MaterialTheme {
        EntradaScreen(
            estado = EntradaEstado(aVerificar = false, nome = "Pessoa 1"),
            onNomeChange = {},
            onCodigoChange = {},
            onCriar = {},
            onEntrar = {}
        )
    }
}
package pt.umaia.cesto.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ConviteTest {

    @Test
    fun `o convite leva o codigo e o sitio para instalar`() {
        val texto = convite("K7MP2Q")

        assertTrue("K7MP2Q" in texto)
        assertTrue("https://github.com/ricardodias06/Cesto/releases/latest" in texto)
    }

    @Test
    fun `colar o convite inteiro da o codigo`() {
        repeat(50) {
            val codigo = novoCodigo()
            assertEquals(codigo, limparCodigo(convite(codigo)))
        }
    }

    @Test
    fun `colar o convite por cima do que ja la estava tambem`() {
        assertEquals("K7MP2Q", limparCodigo("ABC" + convite("K7MP2Q").replace("\n", " ")))
    }

    @Test
    fun `escrever letra a letra continua igual`() {
        assertEquals("K7M", limparCodigo("k7m"))
        assertEquals("K7MP2Q", limparCodigo("K7MP2QX"))
    }
}

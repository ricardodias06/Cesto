package pt.umaia.cesto.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CodigoTest {

    private val permitidas = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

    @Test
    fun `o codigo novo tem 6 caracteres sem I O 0 nem 1`() {
        repeat(1000) {
            val codigo = novoCodigo()
            assertEquals(6, codigo.length)
            assertTrue(codigo, codigo.all { it in permitidas })
        }
    }

    @Test
    fun `os codigos novos quase nunca se repetem`() {
        val codigos = List(1000) { novoCodigo() }.toSet()

        assertTrue(codigos.size > 990)
    }

    @Test
    fun `o codigo escrito passa a maiusculas e perde espacos e tracos`() {
        assertEquals("ABC234", limparCodigo("abc234"))
        assertEquals("ABC234", limparCodigo(" abc-234 "))
        assertEquals("ABC234", limparCodigo("ABC234XYZ"))
        assertEquals("", limparCodigo("#?! "))
    }
}

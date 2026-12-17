package pt.umaia.cesto.util

import org.junit.Assert.assertEquals
import org.junit.Test

class FormatacaoTest {

    @Test
    fun `o preco leva virgula duas casas e o euro`() {
        assertEquals("1,50 €", formatarPreco(1.5))
        assertEquals("0,89 €", formatarPreco(0.89))
        assertEquals("0,00 €", formatarPreco(0.0))
    }

    @Test
    fun `contas com centimos nao mostram casas a mais`() {
        assertEquals("0,30 €", formatarPreco(0.1 * 3))
        assertEquals("13,00 €", formatarPreco(12.999))
    }

    @Test
    fun `precos grandes nao levam separador dos milhares`() {
        assertEquals("1234,50 €", formatarPreco(1234.5))
    }
}

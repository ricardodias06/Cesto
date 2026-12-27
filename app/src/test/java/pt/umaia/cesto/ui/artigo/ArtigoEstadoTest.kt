package pt.umaia.cesto.ui.artigo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ArtigoEstadoTest {

    @Test
    fun `o total muda com o preco e a quantidade`() {
        assertEquals(17.98, ArtigoEstado(nome = "Fraldas", preco = "8,99", quantidade = 2).total!!, 0.001)
    }

    @Test
    fun `sem preco nao ha total`() {
        assertNull(ArtigoEstado(nome = "Fraldas").total)
        assertNull(ArtigoEstado(nome = "Fraldas", preco = "8,9,9").total)
    }

    @Test
    fun `num produto do catalogo o campo vazio volta ao preco do catalogo`() {
        val estado = ArtigoEstado(nome = "Leite", mudar = true, vosso = false, precoNoCatalogo = 0.89, quantidade = 2)
        assertEquals(0.89, estado.precoFinal!!, 0.0001)
        assertEquals(1.78, estado.total!!, 0.001)
        assertTrue(estado.semErros)
    }

    @Test
    fun `num artigo vosso o campo vazio e sem preco`() {
        assertEquals(0.0, ArtigoEstado(nome = "Fraldas").precoFinal!!, 0.0)
        assertTrue(ArtigoEstado(nome = "Fraldas").semErros)
    }

    @Test
    fun `diz o que falta corrigir`() {
        val semNome = ArtigoEstado(nome = "  ").comErros()
        assertEquals("Escreve o nome do artigo.", semNome.erroNome)
        assertNull(semNome.erroPreco)

        val mauPreco = ArtigoEstado(nome = "Fraldas", preco = "8,9,9").comErros()
        assertEquals("Escreve o preço assim: 2,49", mauPreco.erroPreco)
        assertFalse(mauPreco.semErros)
    }
}

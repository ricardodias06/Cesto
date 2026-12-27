package pt.umaia.cesto.ui.produtos

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import pt.umaia.cesto.data.model.Produto

class ProdutosEstadoTest {

    private val agua = Produto(id = "p15", nome = "Água", categoria = "Bebidas")
    private val sumo = Produto(id = "p16", nome = "Sumo", categoria = "Bebidas", emPromocao = true)
    private val banana = Produto(id = "p07", nome = "Bananas", categoria = "Frutas e Legumes")
    private val produtos = listOf(agua, sumo, banana)

    @Test
    fun `os produtos ficam separados por categoria, pela ordem em que vieram`() {
        val grupos = ProdutosEstado(produtos = produtos).grupos

        assertEquals(listOf("Bebidas", "Frutas e Legumes"), grupos.keys.toList())
        assertEquals(listOf(agua, sumo), grupos["Bebidas"])
    }

    @Test
    fun `nas promocoes so aparecem categorias com promocoes`() {
        val estado = ProdutosEstado(produtos = produtos, filtro = PROMOCOES)

        assertEquals(mapOf("Bebidas" to listOf(sumo)), estado.grupos)
    }

    @Test
    fun `sem produtos nao ha grupos`() {
        assertTrue(ProdutosEstado().grupos.isEmpty())
    }

    private val fraldas = Produto(id = "xABC234", nome = "Fraldas", preco = 8.99)

    @Test
    fun `os vossos artigos vem primeiro e so em Todos`() {
        val estado = ProdutosEstado(produtos = produtos, vossos = listOf(fraldas))

        assertEquals(listOf(VOSSOS, "Bebidas", "Frutas e Legumes"), estado.grupos.keys.toList())
        assertEquals(listOf("Bebidas"), estado.copy(filtro = "Bebidas").grupos.keys.toList())
        assertTrue(VOSSOS !in estado.filtros)
    }

    @Test
    fun `a procura nao liga a acentos nem a maiusculas nem a ordem das palavras`() {
        val leite = Produto(id = "p01", nome = "Leite Meio-Gordo 1L")
        val estado = ProdutosEstado(produtos = listOf(agua, leite), vossos = listOf(fraldas))

        assertEquals(listOf(agua), estado.copy(procura = "AGUA").achados)
        assertEquals(listOf(leite), estado.copy(procura = "gordo leite ").achados)
        assertEquals(listOf(fraldas), estado.copy(procura = "fral").achados)
    }

    @Test
    fun `oferece juntar o que se escreveu se ainda nao existir`() {
        val estado = ProdutosEstado(produtos = listOf(agua), vossos = listOf(fraldas), podeJuntar = true)

        assertEquals("Pilhas AA", estado.copy(procura = " pilhas AA ").novo)
        assertEquals("Agu", estado.copy(procura = "agu").novo)
        assertEquals(null, estado.copy(procura = "agua").novo)
        assertEquals(null, estado.copy(procura = "FRALDAS").novo)
        assertEquals(null, estado.copy(procura = "  ").novo)
        assertEquals(30, estado.copy(procura = "a".repeat(50)).novo?.length)
        assertEquals(null, estado.copy(procura = "pilhas", podeJuntar = false).novo)
    }
}

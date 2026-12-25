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
}

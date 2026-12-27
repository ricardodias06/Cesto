package pt.umaia.cesto.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import pt.umaia.cesto.data.model.Alteracao
import pt.umaia.cesto.data.model.TipoAlteracao

class ArtigosTest {

    private fun juntou(id: String, produto: String, nome: String, preco: Double, hora: Long) = Alteracao(
        id = id, codigo = "ABC234", produtoId = produto, tipo = TipoAlteracao.ADICIONAR, autor = "eu",
        autorNome = "Pessoa 1", hora = hora, nome = nome, preco = preco, quantidade = 1,
    )

    @Test
    fun `o mesmo nome da o mesmo artigo nos dois telemoveis`() {
        assertEquals(idDoArtigo("Pão ralado"), idDoArtigo("  pao   RALADO "))
        assertNotEquals(idDoArtigo("Fraldas"), idDoArtigo("Pilhas"))
        assertTrue(Regex("x[A-Z2-9]{6}").matches(idDoArtigo("Fraldas")))
    }

    @Test
    fun `os vossos artigos ficam guardados com o ultimo nome e preco`() {
        val x = idDoArtigo("Fraldas")
        val vossos = artigosVossos(
            listOf(
                juntou("A", x, "Fraldas", 8.99, 10), juntou("B", x, "Fraldas T4", 9.49, 20),
                juntou("C", "p01", "Leite", 0.89, 30), juntou("D", idDoArtigo("Alhos"), "Alhos", 0.0, 5),
            )
        )
        assertEquals(listOf("Alhos" to 0.0, "Fraldas T4" to 9.49), vossos.map { it.nome to it.preco })
        assertTrue(eVosso(vossos.first().id))
        assertEquals(false, eVosso("p01"))
    }

    @Test
    fun `o preco le-se com virgula ou ponto`() {
        assertEquals(2.49, lerPreco("2,49")!!, 0.0001)
        assertEquals(2.5, lerPreco(" 2.5 ")!!, 0.0001)
        assertEquals(3.0, lerPreco("3 €")!!, 0.0001)
        for (mau in listOf("", "8,9,9", "abc", "-1", "2,499", "12345", ",")) assertNull(mau, lerPreco(mau))
    }

    @Test
    fun `o preco escreve-se como se le`() {
        assertEquals("0,95", escreverPreco(0.95))
        assertEquals("", escreverPreco(0.0))
        assertEquals(12.5, lerPreco(escreverPreco(12.5))!!, 0.0001)
    }
}

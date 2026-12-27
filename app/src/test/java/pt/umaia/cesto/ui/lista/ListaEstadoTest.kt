package pt.umaia.cesto.ui.lista

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import pt.umaia.cesto.data.model.ItemLista

class ListaEstadoTest {

    private fun item(produto: String) = ItemLista("ABC234", produto, "Produto $produto", "", 1.0, 1)

    @Test
    fun `o removido fica no mesmo sitio`() {
        val estado = ListaEstado(itens = listOf(item("p01"), item("p03")), removidos = listOf(item("p02")))
        assertEquals(listOf("p01", "p02", "p03"), estado.linhas.map { it.produtoId })
        assertTrue(estado.saiu(item("p02")))
    }

    @Test
    fun `o reposto volta a ser uma linha normal`() {
        val estado = ListaEstado(itens = listOf(item("p01"), item("p02")), removidos = listOf(item("p02")))
        assertEquals(listOf("p01", "p02"), estado.linhas.map { it.produtoId })
        assertEquals(false, estado.saiu(item("p02")))
    }

    @Test
    fun `o ultimo produto removido ainda se pode repor`() {
        assertEquals(1, ListaEstado(removidos = listOf(item("p01"))).linhas.size)
    }

    @Test
    fun `o removido nao conta para o total`() {
        val estado = ListaEstado(itens = listOf(item("p01")), removidos = listOf(item("p02")))
        assertEquals(1.0, estado.total, 0.001)
    }
}

package pt.umaia.cesto.ui.lista

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import pt.umaia.cesto.data.model.ItemLista

class GruposTest {

    private fun item(id: String, nome: String, apanhado: Boolean = false) =
        ItemLista("ABC234", id, nome, "", 1.0, 1, if (apanhado) "uid-pessoa-1" else null)

    private val pao = item("p05", "Pão de Forma")
    private val leite = item("p01", "Leite", apanhado = true)
    private val iogurte = item("p02", "Iogurte")
    private val fraldas = item("xABC234", "Fraldas")
    private val catalogo = mapOf("p05" to "Padaria", "p01" to "Laticínios", "p02" to "Laticínios")
    private val estado = ListaEstado(itens = listOf(leite, fraldas, iogurte, pao), catalogo = catalogo)

    @Test
    fun `cada produto fica na sua categoria e os outros no fim`() {
        assertEquals(listOf("Padaria", "Laticínios", "Outros"), estado.grupos.map { it.categoria })
        assertEquals(listOf(iogurte, leite), estado.grupos[1].linhas)
    }

    @Test
    fun `segue a ordem de cada pessoa`() {
        val minha = estado.copy(ordem = listOf("Outros", "Laticínios"))

        assertEquals(listOf("Outros", "Laticínios", "Padaria"), minha.grupos.map { it.categoria })
    }

    @Test
    fun `a categoria que escolhi ganha a do catalogo`() {
        val minha = estado.copy(escolhidas = mapOf("xABC234" to "Padaria"))

        assertEquals(listOf(fraldas, pao), minha.grupos.first().linhas)
    }

    @Test
    fun `diz quantos faltam`() {
        assertEquals(listOf("falta 1", "falta 1", "falta 1"), estado.grupos.map(::textoDoGrupo))
        val tudo = estado.copy(itens = listOf(leite))
        assertEquals("tudo no carrinho", textoDoGrupo(tudo.grupos.single()))
        val dois = estado.copy(itens = listOf(iogurte, item("p03", "Queijo")), catalogo = emptyMap())
        assertEquals("faltam 2", textoDoGrupo(dois.grupos.single()))
    }

    @Test
    fun `um produto acabado de remover fica no sitio mas nao conta`() {
        val sem = estado.copy(itens = listOf(leite, pao), removidos = listOf(iogurte, fraldas))

        assertEquals(listOf(iogurte, leite), sem.grupos[1].linhas)
        assertEquals("tudo no carrinho", textoDoGrupo(sem.grupos[1]))
        assertNull(textoDoGrupo(sem.grupos[2]))
    }

    @Test
    fun `marcar um produto nao o muda de sitio`() {
        val marcado = estado.copy(itens = estado.itens.map { if (it == iogurte) item("p02", "Iogurte", apanhado = true) else it })

        assertEquals(estado.linhas.map { it.produtoId }, marcado.linhas.map { it.produtoId })
    }
}

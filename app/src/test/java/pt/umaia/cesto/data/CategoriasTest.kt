package pt.umaia.cesto.data

import org.junit.Assert.assertEquals
import org.junit.Test

class CategoriasTest {

    @Test
    fun `quem ainda nao escolheu fica com a ordem da app`() {
        assertEquals(CATEGORIAS, comTodas(emptyList()))
    }

    @Test
    fun `a ordem guardada fica em cima e as que faltam vao para o fim`() {
        val ordem = comTodas(listOf("Limpeza", "Padaria"))

        assertEquals(listOf("Limpeza", "Padaria", "Frutas e Legumes"), ordem.take(3))
        assertEquals(CATEGORIAS.size, ordem.size)
    }

    @Test
    fun `uma categoria nova no catalogo tambem aparece`() {
        assertEquals("Animais", comTodas(emptyList(), listOf("Padaria", "Animais")).last())
    }

    @Test
    fun `subir e descer trocam com a vizinha`() {
        val ordem = listOf("A", "B", "C")

        assertEquals(listOf("B", "A", "C"), mover(ordem, "B", -1))
        assertEquals(listOf("A", "C", "B"), mover(ordem, "B", 1))
    }

    @Test
    fun `nas pontas nao ha para onde ir`() {
        val ordem = listOf("A", "B")

        assertEquals(ordem, mover(ordem, "A", -1))
        assertEquals(ordem, mover(ordem, "B", 1))
        assertEquals(ordem, mover(ordem, "Z", 1))
    }

    @Test
    fun `a minha escolha ganha ao catalogo e sem nenhuma fica em outros`() {
        val catalogo = mapOf("p01" to "Laticínios", "p02" to "")

        assertEquals("Bebidas", categoriaDe("p01", mapOf("p01" to "Bebidas"), catalogo))
        assertEquals("Laticínios", categoriaDe("p01", emptyMap(), catalogo))
        assertEquals(OUTROS, categoriaDe("p02", emptyMap(), catalogo))
        assertEquals(OUTROS, categoriaDe("xABC234", emptyMap(), catalogo))
    }
}

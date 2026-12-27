package pt.umaia.cesto.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import pt.umaia.cesto.data.model.Alteracao
import pt.umaia.cesto.data.model.Membro
import pt.umaia.cesto.data.model.TipoAlteracao

class ContactosTest {

    private val eu = Membro("aaaaaa1111", "Pessoa 1")
    private val outra = Membro("bbbbbb2222", "Pessoa 2", "15555215556")

    private fun alteracao(produto: String, tipo: TipoAlteracao) = Alteracao(
        id = "A$produto", codigo = "ABC234", produtoId = produto, tipo = tipo,
        autor = outra.uid, autorNome = outra.nome, hora = 1,
    )

    private val nomes = mapOf("p01" to "Leite", "p05" to "Pão")

    @Test
    fun `o numero fica so com algarismos e o mais do inicio`() {
        assertEquals("+351912345678", limparNumero("+351 912 345 678"))
        assertEquals("912345678", limparNumero("912-345-678"))
        assertEquals("912345678", limparNumero("912+345678abc"))
    }

    @Test
    fun `so aceita numeros que as regras da Firebase aceitam`() {
        assertTrue(numeroValido("+351912345678"))
        assertTrue(numeroValido("5556"))
        assertFalse(numeroValido("123"))
        assertFalse(numeroValido("+"))
        assertFalse(numeroValido("1234567890123456"))
    }

    @Test
    fun `descobre quem mandou e ignora o proprio e quem nao e da lista`() {
        assertEquals(outra, quemMandou("bbbbbb", eu.uid, listOf(eu, outra)))
        assertNull(quemMandou("aaaaaa", eu.uid, listOf(eu, outra)))
        assertNull(quemMandou("cccccc", eu.uid, listOf(eu, outra)))
    }

    @Test
    fun `se duas pessoas tiverem o mesmo inicio nao adivinha`() {
        assertNull(quemMandou("bbbbbb", eu.uid, listOf(eu, outra, Membro("bbbbbb3333", "Pessoa 3"))))
    }

    @Test
    fun `o aviso diz quem fez e o que fez`() {
        fun aviso(tipo: TipoAlteracao) = textoDoAviso(listOf(alteracao("p01", tipo)), nomes)

        assertEquals("Leite: acrescentado à lista", aviso(TipoAlteracao.ADICIONAR))
        assertEquals("Leite: já está no carrinho", aviso(TipoAlteracao.MARCAR))
        assertEquals("Leite: saiu do carrinho", aviso(TipoAlteracao.DESMARCAR))
        assertEquals("Leite: tirado da lista", aviso(TipoAlteracao.REMOVER))
    }

    @Test
    fun `mudar a quantidade e um aviso so mesmo que chegue em dois SMS`() {
        val junta = alteracao("p01", TipoAlteracao.ADICIONAR).copy(id = "A1", vistos = listOf("J1"), quantidade = 4)
        val tira = alteracao("p01", TipoAlteracao.REMOVER).copy(id = "A2", vistos = listOf("J1"))

        assertEquals("Leite: agora são 4", textoDoAviso(listOf(junta, tira), nomes))
        assertEquals("Leite: agora são 4", textoDoAviso(listOf(junta), nomes))
        assertEquals("", textoDoAviso(listOf(tira), nomes, todas = listOf(junta, tira)))
    }

    @Test
    fun `varias alteracoes vao numa linha cada`() {
        val duas = listOf(alteracao("p01", TipoAlteracao.MARCAR), alteracao("p99", TipoAlteracao.REMOVER))

        assertEquals("Leite: já está no carrinho\nProduto: tirado da lista", textoDoAviso(duas, nomes))
    }
}

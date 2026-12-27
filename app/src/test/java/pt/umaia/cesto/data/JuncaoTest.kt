package pt.umaia.cesto.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import pt.umaia.cesto.data.model.Alteracao
import pt.umaia.cesto.data.model.ItemJunto
import pt.umaia.cesto.data.model.TipoAlteracao

class JuncaoTest {

    private val p1 = "uid-pessoa-1"
    private val p2 = "uid-pessoa-2"
    private val nomes = mapOf(p1 to "Pessoa 1", p2 to "Pessoa 2")

    private fun adicionar(id: String, autor: String, produto: String, quantidade: Int, hora: Long) =
        Alteracao(
            id = id, codigo = "ABC234", produtoId = produto, tipo = TipoAlteracao.ADICIONAR,
            autor = autor, autorNome = nomes.getValue(autor), hora = hora,
            nome = "Leite", emoji = "🥛", preco = 0.89, quantidade = quantidade,
        )

    private fun marcar(id: String, autor: String, produto: String, hora: Long, quantidade: Int = 1) =
        Alteracao(
            id = id, codigo = "ABC234", produtoId = produto, tipo = TipoAlteracao.MARCAR,
            autor = autor, autorNome = nomes.getValue(autor), hora = hora,
            nome = "Leite", emoji = "🥛", preco = 0.89, quantidade = quantidade,
        )

    private fun desmarcar(id: String, autor: String, produto: String, hora: Long, vistos: List<String>) =
        Alteracao(
            id = id, codigo = "ABC234", produtoId = produto, tipo = TipoAlteracao.DESMARCAR,
            autor = autor, autorNome = nomes.getValue(autor), hora = hora, vistos = vistos,
        )

    private fun remover(id: String, autor: String, produto: String, hora: Long, vistos: List<String>) =
        Alteracao(
            id = id, codigo = "ABC234", produtoId = produto, tipo = TipoAlteracao.REMOVER,
            autor = autor, autorNome = nomes.getValue(autor), hora = hora, vistos = vistos,
        )

    private fun <T> todasAsOrdens(lista: List<T>): List<List<T>> {
        if (lista.size <= 1) return listOf(lista)
        val ordens = mutableListOf<List<T>>()
        for (i in lista.indices) {
            val resto = lista.toMutableList()
            val primeiro = resto.removeAt(i)
            for (ordem in todasAsOrdens(resto)) ordens.add(listOf(primeiro) + ordem)
        }
        return ordens
    }

    private fun so(itens: List<ItemJunto>): ItemJunto {
        assertEquals(1, itens.size)
        return itens[0]
    }

    @Test
    fun `marcar mete o produto no carrinho de quem marcou`() {
        val item = so(juntar(listOf(
            adicionar("a1", p1, "p01", 2, hora = 1),
            marcar("m1", p2, "p01", hora = 2, quantidade = 2),
        )))

        assertEquals(2, item.quantidade)
        assertEquals(mapOf(p2 to "Pessoa 2"), item.noCarrinho)
        assertTrue(item.apanhado)
        assertFalse(item.aDobrar)
    }

    @Test
    fun `os dois marcam o mesmo produto sem rede e ficam as duas marcacoes com aviso a dobrar`() {
        val adicao = adicionar("a1", p1, "p17", 1, hora = 1)
        val daPessoa1 = marcar("m1", p1, "p17", hora = 10)
        val daPessoa2 = marcar("m2", p2, "p17", hora = 11)

        val noTelemovel1 = juntar(listOf(adicao, daPessoa1, daPessoa2))
        val noTelemovel2 = juntar(listOf(adicao, daPessoa2, daPessoa1))

        assertEquals(noTelemovel1, noTelemovel2)
        val item = so(noTelemovel1)
        assertEquals(mapOf(p1 to "Pessoa 1", p2 to "Pessoa 2"), item.noCarrinho)
        assertTrue(item.aDobrar)
    }

    @Test
    fun `as mesmas alteracoes em qualquer ordem dao sempre a mesma lista`() {
        val alteracoes = listOf(
            adicionar("a1", p1, "p01", 1, hora = 1),
            adicionar("a2", p2, "p17", 1, hora = 2),
            marcar("m1", p1, "p17", hora = 10),
            marcar("m2", p2, "p17", hora = 11),
            desmarcar("d1", p1, "p17", hora = 12, vistos = listOf("m1")),
            remover("r1", p2, "p01", hora = 13, vistos = listOf("a1")),
            adicionar("a3", p1, "p01", 3, hora = 14),
        )

        val esperado = juntar(alteracoes)
        for (ordem in todasAsOrdens(alteracoes)) {
            assertEquals(esperado, juntar(ordem))
        }

        assertEquals(2, esperado.size)
        assertEquals(3, esperado[0].quantidade)
        assertEquals(mapOf(p2 to "Pessoa 2"), esperado[1].noCarrinho)
    }

    @Test
    fun `uma alteracao repetida conta so uma vez`() {
        val adicao = adicionar("a1", p1, "p01", 2, hora = 1)

        val item = so(juntar(listOf(adicao, adicao, adicao)))

        assertEquals(2, item.quantidade)
    }

    @Test
    fun `desmarcar so tira as marcacoes que a pessoa viu`() {
        val item = so(juntar(listOf(
            adicionar("a1", p1, "p17", 1, hora = 1),
            marcar("m1", p1, "p17", hora = 10),
            marcar("m2", p2, "p17", hora = 11),
            desmarcar("d1", p1, "p17", hora = 12, vistos = listOf("m1")),
        )))

        assertEquals(mapOf(p2 to "Pessoa 2"), item.noCarrinho)
        assertEquals(listOf("m2"), item.marcacoes)
    }

    @Test
    fun `desmarcar que chega antes da marcacao continua a anula-la`() {
        val adicao = adicionar("a1", p1, "p17", 1, hora = 1)
        val marcacao = marcar("m1", p1, "p17", hora = 10)
        val desmarcacao = desmarcar("d1", p2, "p17", hora = 12, vistos = listOf("m1"))

        val soComDesmarcar = so(juntar(listOf(adicao, desmarcacao)))
        val comTudo = so(juntar(listOf(adicao, desmarcacao, marcacao)))

        assertFalse(soComDesmarcar.apanhado)
        assertFalse(comTudo.apanhado)
    }

    @Test
    fun `remover depois de ver tudo tira o produto da lista`() {
        val itens = juntar(listOf(
            adicionar("a1", p1, "p01", 1, hora = 1),
            marcar("m1", p2, "p01", hora = 2),
            remover("r1", p1, "p01", hora = 3, vistos = listOf("a1", "m1")),
        ))

        assertTrue(itens.isEmpty())
    }

    @Test
    fun `remover nao apaga o que o outro acrescentou ao mesmo tempo`() {
        val item = so(juntar(listOf(
            adicionar("a1", p1, "p01", 1, hora = 1),
            remover("r1", p1, "p01", hora = 10, vistos = listOf("a1")),
            adicionar("a2", p2, "p01", 2, hora = 11),
        )))

        assertEquals(2, item.quantidade)
        assertEquals(listOf("a2"), item.adicoes)
    }

    @Test
    fun `remover nao tira o produto do carrinho de quem o marcou ao mesmo tempo`() {
        val item = so(juntar(listOf(
            adicionar("a1", p1, "p01", 2, hora = 1),
            remover("r1", p1, "p01", hora = 10, vistos = listOf("a1")),
            marcar("m1", p2, "p01", hora = 11, quantidade = 2),
        )))

        assertEquals(2, item.quantidade)
        assertEquals(mapOf(p2 to "Pessoa 2"), item.noCarrinho)
    }

    @Test
    fun `os dois acrescentam o mesmo produto e as quantidades somam ate 99`() {
        val juntos = so(juntar(listOf(
            adicionar("a1", p1, "p01", 1, hora = 1),
            adicionar("a2", p2, "p01", 1, hora = 2),
        )))
        val demais = so(juntar(listOf(
            adicionar("a1", p1, "p01", 60, hora = 1),
            adicionar("a2", p2, "p01", 60, hora = 2),
        )))

        assertEquals(2, juntos.quantidade)
        assertEquals(99, demais.quantidade)
    }

    @Test
    fun `se pedem mais do que esta no carrinho o produto volta a ficar por apanhar`() {
        val item = so(juntar(listOf(
            adicionar("a1", p1, "p01", 1, hora = 1),
            marcar("m1", p1, "p01", hora = 2, quantidade = 1),
            adicionar("a2", p2, "p01", 2, hora = 3),
        )))

        assertEquals(3, item.quantidade)
        assertEquals(1, item.apanhados)
        assertFalse(item.apanhado)
        assertEquals(mapOf(p1 to "Pessoa 1"), item.noCarrinho)
    }

    @Test
    fun `marcar outra vez depois de pedirem mais apanha tudo`() {
        val item = so(juntar(listOf(
            adicionar("a1", p1, "p01", 1, hora = 1),
            marcar("m1", p1, "p01", hora = 2, quantidade = 1),
            adicionar("a2", p2, "p01", 2, hora = 3),
            marcar("m2", p1, "p01", hora = 4, quantidade = 3),
        )))

        assertTrue(item.apanhado)
        assertFalse(item.aDobrar)
    }

    @Test
    fun `enquanto faltar produto nao ha aviso a dobrar`() {
        val item = so(juntar(listOf(
            adicionar("a1", p1, "p01", 1, hora = 1),
            marcar("m1", p1, "p01", hora = 2, quantidade = 1),
            marcar("m2", p2, "p01", hora = 3, quantidade = 1),
            adicionar("a2", p2, "p01", 2, hora = 4),
        )))

        assertFalse(item.apanhado)
        assertFalse(item.aDobrar)
    }

    @Test
    fun `desmarcar nao apaga o produto e nao mexe noutros produtos`() {
        val itens = juntar(listOf(
            adicionar("a1", p1, "p01", 1, hora = 1),
            adicionar("a2", p1, "p05", 1, hora = 2),
            marcar("m1", p1, "p05", hora = 3),
            desmarcar("d1", p2, "p01", hora = 4, vistos = listOf("a1", "m1")),
        ))

        assertEquals(listOf("p01", "p05"), itens.map { it.produtoId })
        assertTrue(itens[1].apanhado)
    }
}

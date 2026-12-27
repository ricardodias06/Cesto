package pt.umaia.cesto.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import pt.umaia.cesto.data.model.Alteracao
import pt.umaia.cesto.data.model.Gesto
import pt.umaia.cesto.data.model.TipoAlteracao

class MudancaTest {

    private val p1 = "uid-pessoa-1"
    private val p2 = "uid-pessoa-2"

    private fun juntou(id: String, hora: Long, quantidade: Int, autor: String = p1, preco: Double = 0.89) = Alteracao(
        id = id, codigo = "ABC234", produtoId = "p01", tipo = TipoAlteracao.ADICIONAR, autor = autor,
        autorNome = nome(autor), hora = hora, nome = "Leite", emoji = "", preco = preco, quantidade = quantidade,
    )

    private fun nome(autor: String) = if (autor == p1) "Pessoa 1" else "Pessoa 2"

    private fun mudar(
        antes: List<Alteracao>, id: String, hora: Long, quantidade: Int,
        autor: String = p1, preco: Double = 0.89, nome: String = "Leite",
    ) = mudanca(juntar(antes).single(), nome, preco, quantidade, "ABC234", autor, nome(autor), listOf("$id+", "$id-"), hora)

    private val inicio = listOf(juntou("J1", 10, 2))

    private fun emQualquerOrdem(alteracoes: List<Alteracao>, quantidade: Int) {
        for (ordem in listOf(alteracoes, alteracoes.reversed(), alteracoes.shuffled(), alteracoes.shuffled())) {
            assertEquals(quantidade, juntar(ordem).single().quantidade)
        }
    }

    @Test
    fun `mudar de 2 para 4 e depois para 1`() {
        val para4 = inicio + mudar(inicio, "A", 20, 4)
        emQualquerOrdem(para4, 4)
        emQualquerOrdem(para4 + mudar(para4, "B", 30, 1), 1)
    }

    @Test
    fun `os dois mudam sem rede e fica a maior`() {
        emQualquerOrdem(inicio + mudar(inicio, "A", 20, 4) + mudar(inicio, "B", 19, 5, autor = p2), 5)
        emQualquerOrdem(inicio + mudar(inicio, "A", 20, 2) + mudar(inicio, "B", 19, 3, autor = p2), 3)
    }

    @Test
    fun `um muda duas vezes e o outro uma sem rede e nao soma`() {
        val para4 = inicio + mudar(inicio, "A", 20, 4)
        emQualquerOrdem(para4 + mudar(para4, "B", 30, 6) + mudar(inicio, "C", 25, 5, autor = p2), 6)
    }

    @Test
    fun `os dois mudam mas so um viu o que se juntou a mais`() {
        val maisUm = inicio + juntou("J2", 15, 1, autor = p2)
        emQualquerOrdem(maisUm + mudar(inicio, "A", 20, 4) + mudar(maisUm, "B", 21, 5, autor = p2), 5)
    }

    @Test
    fun `juntar mais ao mesmo tempo continua a somar`() {
        emQualquerOrdem(inicio + mudar(inicio, "A", 20, 4) + juntou("J2", 21, 1, autor = p2), 5)
    }

    @Test
    fun `se so chegou metade da mudanca o produto nao desaparece nem soma`() {
        emQualquerOrdem(inicio + mudar(inicio, "A", 20, 4).first(), 4)
    }

    @Test
    fun `remover ao mesmo tempo nao apaga a mudanca do outro`() {
        val remove = remocao(juntar(inicio).single(), "ABC234", p2, "Pessoa 2", "R1", 21)
        emQualquerOrdem(inicio + mudar(inicio, "A", 20, 4) + remove, 4)
    }

    @Test
    fun `mudar remover e repor volta com a quantidade mudada`() {
        val para4 = inicio + mudar(inicio, "A", 20, 4)
        val sem = para4 + remocao(juntar(para4).single(), "ABC234", p1, "Pessoa 1", "R1", 30)
        assertTrue(juntar(sem).isEmpty())
        val fora = verHistorico(sem, p1).fora.single()
        assertEquals(4, fora.quantidade)
        emQualquerOrdem(sem + reposicao(fora, "ABC234", p1, "Pessoa 1", "V1", 40), 4)
    }

    @Test
    fun `aumentar o que ja esta no carrinho deixa a faltar o resto`() {
        val marcado = inicio + marcacao(juntar(inicio).single(), "ABC234", p2, "Pessoa 2", "M1", 15)
        val item = juntar(marcado + mudar(marcado, "A", 20, 4)).single()
        assertEquals(4, item.quantidade)
        assertEquals(2, item.apanhados)
        assertEquals(false, item.apanhado)
        assertTrue(juntar(marcado + mudar(marcado, "B", 20, 1)).single().apanhado)
    }

    @Test
    fun `o preco e o nome novos ficam mesmo que o outro marque depois com o preco antigo`() {
        val marcaSemSaber = marcacao(juntar(inicio).single(), "ABC234", p2, "Pessoa 2", "M1", 30)
        val item = juntar(inicio + mudar(inicio, "A", 20, 2, preco = 0.95, nome = "Leite magro") + marcaSemSaber).single()
        assertEquals(0.95, item.preco, 0.0001)
        assertEquals("Leite magro", item.nome)
    }

    @Test
    fun `alteracoes estragadas que se apontam uma a outra nao prendem a app`() {
        val a = juntou("A", 10, 2).copy(vistos = listOf("B"))
        val b = juntou("B", 11, 3).copy(vistos = listOf("A"))
        assertEquals(3, juntar(listOf(a, b)).single().quantidade)
    }

    @Test
    fun `o historico mostra uma mudanca e nao uma remocao`() {
        val passos = verHistorico(inicio + mudar(inicio, "A", 20, 4, preco = 0.95), p2).passos
        assertEquals(listOf(Gesto.MUDOU, Gesto.JUNTOU), passos.map { it.gesto })
        val passo = passos.first()
        assertEquals("Pessoa 1", passo.quem)
        assertEquals(2, passo.quantidade)
        assertEquals("Leite", passo.nome)
        assertEquals(4, passo.depois?.quantidade)
        assertEquals(0.95, passo.depois?.preco ?: 0.0, 0.0001)
        assertEquals(null, passo.depois?.nome)
    }

    @Test
    fun `as mudancas dos dois aparecem as duas no historico`() {
        val passos = verHistorico(inicio + mudar(inicio, "A", 20, 4) + mudar(inicio, "B", 19, 5, autor = p2), p1).passos
        assertEquals(listOf(4, 5), passos.filter { it.gesto == Gesto.MUDOU }.map { it.depois?.quantidade })
    }

    @Test
    fun `quem so muda a quantidade nao desfaz o preco que o outro mudou`() {
        val preco = inicio + mudar(inicio, "A", 20, 2, preco = 0.95)
        val maisDuas = preco + mudar(preco, "B", 25, 4, preco = 0.95)
        val soQuantidade = mudar(inicio, "C", 30, 5, autor = p2)
        for (tudo in listOf(preco + soQuantidade, maisDuas + soQuantidade)) {
            val item = juntar(tudo.shuffled()).single()
            assertEquals(5, item.quantidade)
            assertEquals(0.95, item.preco, 0.0001)
        }
    }

    @Test
    fun `os dois mudam o preco e fica o mais recente`() {
        val dois = mudar(inicio, "A", 20, 2, preco = 0.95) + mudar(inicio, "B", 21, 2, autor = p2, preco = 0.99)
        assertEquals(0.99, juntar(inicio + dois).single().preco, 0.0001)
    }

    @Test
    fun `juntar mais do catalogo nao desfaz o preco mudado`() {
        val mudado = inicio + mudar(inicio, "A", 20, 2, preco = 0.95) + juntou("J2", 30, 1)
        assertEquals(0.95, juntar(mudado).single().preco, 0.0001)
    }

    @Test
    fun `voltar ao preco antigo fica com o antigo`() {
        val mudado = inicio + mudar(inicio, "A", 20, 2, preco = 0.95)
        assertEquals(0.89, juntar(mudado + mudar(mudado, "B", 30, 2)).single().preco, 0.0001)
    }

    @Test
    fun `um preco ja antigo nao ganha ao que o outro acabou de mudar`() {
        val antes = inicio + mudar(inicio, "A", 20, 1, preco = 0.95)
        val preco = mudar(antes, "B", 30, 2, preco = 1.05)
        val soQuantidade = mudar(antes, "C", 31, 3, autor = p2, preco = 0.95)
        val item = juntar((antes + preco + soQuantidade).shuffled()).single()
        assertEquals(3, item.quantidade)
        assertEquals(1.05, item.preco, 0.0001)
    }
}

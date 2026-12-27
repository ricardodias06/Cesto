package pt.umaia.cesto.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import pt.umaia.cesto.data.model.Alteracao
import pt.umaia.cesto.data.model.Gesto
import pt.umaia.cesto.data.model.TipoAlteracao

class HistoricoTest {

    private val p1 = "uid-pessoa-1"
    private val p2 = "uid-pessoa-2"

    private fun alteracao(
        id: String, tipo: TipoAlteracao, hora: Long,
        autor: String = p1, produto: String = "p01", quantidade: Int = 0, vistos: List<String> = emptyList(),
    ) = Alteracao(
        id = id, codigo = "ABC234", produtoId = produto, tipo = tipo,
        autor = autor, autorNome = if (autor == p1) "Pessoa 1" else "Pessoa 2", hora = hora,
        nome = if (quantidade > 0) "Leite" else "", emoji = "🥛", preco = 0.89,
        quantidade = quantidade, vistos = vistos,
    )

    private val junta = alteracao("J1", TipoAlteracao.ADICIONAR, 10, quantidade = 2)
    private val marca = alteracao("M1", TipoAlteracao.MARCAR, 20, autor = p2, quantidade = 2)
    private val remove = alteracao("R1", TipoAlteracao.REMOVER, 30, autor = p2, vistos = listOf("J1", "M1"))

    private fun repor(alteracoes: List<Alteracao>, id: String, hora: Long, uid: String = p1) =
        reposicao(verHistorico(alteracoes, uid).fora.single(), "ABC234", uid, "Pessoa", id, hora)

    @Test
    fun `lista nova nao tem historico`() {
        val historico = verHistorico(emptyList(), p1)
        assertTrue(historico.fora.isEmpty())
        assertTrue(historico.passos.isEmpty())
    }

    @Test
    fun `os passos vem do mais recente para o mais antigo`() {
        val desmarca = alteracao("D1", TipoAlteracao.DESMARCAR, 25, autor = p2, vistos = listOf("M1"))
        val passos = verHistorico(listOf(marca, remove, junta, desmarca), p1).passos
        assertEquals(listOf(Gesto.REMOVEU, Gesto.DESMARCOU, Gesto.APANHOU, Gesto.JUNTOU), passos.map { it.gesto })
    }

    @Test
    fun `a remocao diz o nome e a quantidade do que saiu`() {
        val passo = verHistorico(listOf(junta, marca, remove), p1).passos.first()
        assertEquals("Leite", passo.nome)
        assertEquals(2, passo.quantidade)
        assertEquals("Pessoa 2", passo.quem)
    }

    @Test
    fun `o meu passo nao leva nome`() {
        assertEquals(null, verHistorico(listOf(junta), p1).passos.single().quem)
        assertEquals("Pessoa 1", verHistorico(listOf(junta), p2).passos.single().quem)
    }

    @Test
    fun `o removido fica fora da lista`() {
        val fora = verHistorico(listOf(junta, marca, remove), p1).fora.single()
        assertEquals("p01", fora.produtoId)
        assertEquals(2, fora.quantidade)
        assertEquals("Pessoa 2", fora.quem)
        assertEquals(30L, fora.hora)
    }

    @Test
    fun `o que voltou a ser junto nao esta fora`() {
        val outraVez = alteracao("J2", TipoAlteracao.ADICIONAR, 40, quantidade = 1)
        assertTrue(verHistorico(listOf(junta, remove, outraVez), p1).fora.isEmpty())
    }

    @Test
    fun `fora mostra a remocao mais recente de cada produto`() {
        val outraVez = alteracao("J2", TipoAlteracao.ADICIONAR, 40, quantidade = 1)
        val removeOutraVez = alteracao("R2", TipoAlteracao.REMOVER, 50, vistos = listOf("J2"))
        val pao = alteracao("J3", TipoAlteracao.ADICIONAR, 5, produto = "p02", quantidade = 3)
        val removePao = alteracao("R3", TipoAlteracao.REMOVER, 60, produto = "p02", vistos = listOf("J3"))
        val fora = verHistorico(listOf(junta, marca, remove, outraVez, removeOutraVez, pao, removePao), p1).fora
        assertEquals(listOf("p02" to 3, "p01" to 1), fora.map { it.produtoId to it.quantidade })
    }

    @Test
    fun `remocao sem o produto conhecido nao aparece`() {
        val historico = verHistorico(listOf(remove), p1)
        assertTrue(historico.passos.isEmpty())
        assertTrue(historico.fora.isEmpty())
    }

    @Test
    fun `reposto volta com a mesma quantidade e por apanhar`() {
        val antes = listOf(junta, marca, remove)
        val depois = antes + repor(antes, "V1", 40)
        val item = juntar(depois).single()
        assertEquals(2, item.quantidade)
        assertTrue(item.noCarrinho.isEmpty())
        assertEquals("Leite", item.nome)
        val historico = verHistorico(depois, p1)
        assertTrue(historico.fora.isEmpty())
        assertEquals(Gesto.REPOS, historico.passos.first().gesto)
    }

    @Test
    fun `os dois reporem sem rede conta uma vez`() {
        val antes = listOf(junta, marca, remove)
        val depois = antes + repor(antes, "V1", 40) + repor(antes, "V2", 41, uid = p2)
        assertEquals(2, juntar(depois).single().quantidade)
        assertEquals(2, juntar(depois.reversed()).single().quantidade)
    }

    @Test
    fun `os dois removerem e reporem sem rede conta uma vez`() {
        val removeTambem = alteracao("R2", TipoAlteracao.REMOVER, 31, vistos = listOf("J1"))
        val nosDois = listOf(junta, marca, remove, removeTambem)
        val reposto1 = repor(listOf(junta, removeTambem), "V1", 40)
        val reposto2 = repor(listOf(junta, marca, remove), "V2", 41, uid = p2)
        assertEquals(2, juntar(nosDois + reposto1 + reposto2).single().quantidade)
    }

    @Test
    fun `remover repor e remover outra vez`() {
        val antes = listOf(junta, marca, remove)
        val comReposto = antes + repor(antes, "V1", 40) + repor(antes, "V2", 41, uid = p2)
        val saiOutraVez = comReposto + remocao(juntar(comReposto).single(), "ABC234", p1, "Pessoa 1", "R9", 50)
        assertTrue(juntar(saiOutraVez).isEmpty())
        val fora = verHistorico(saiOutraVez, p1).fora.single()
        assertEquals(2, fora.quantidade)
        assertEquals(null, fora.quem)
        assertEquals(2, juntar(saiOutraVez + repor(saiOutraVez, "V3", 60)).single().quantidade)
    }

    @Test
    fun `repor e juntar outra vez sao dois pedidos`() {
        val antes = listOf(junta, marca, remove)
        val maisUm = alteracao("J2", TipoAlteracao.ADICIONAR, 41, autor = p2, quantidade = 1)
        assertEquals(3, juntar(antes + repor(antes, "V1", 40) + maisUm).single().quantidade)
    }

    @Test
    fun `a reposicao cabe num SMS e chega inteira`() {
        val adicao = alteracao("AAAAAAAA", TipoAlteracao.ADICIONAR, 1_800_000_000_000, quantidade = 2)
        val saida = alteracao("BBBBBBBB", TipoAlteracao.REMOVER, 1_800_000_000_001, vistos = listOf("AAAAAAAA"))
        val volta = repor(listOf(adicao, saida), "CCCCCCCC", 1_800_000_000_002)
        assertTrue(cabeNumSms(volta))
        val texto = escreverAlteracoes("ABC234", "abcdefgh", listOf(volta), "chave", "codigo-app0", emptyMap())!!.texto
        val lida = lerSms(texto, "ABC234", "chave")!!.alteracoes.single()
        assertEquals(volta.vistos, lida.vistos)
        assertEquals(TipoAlteracao.ADICIONAR, lida.tipo)
        assertEquals(volta, daFirebase("ABC234", volta.id, paraFirebase(volta)))
    }
}

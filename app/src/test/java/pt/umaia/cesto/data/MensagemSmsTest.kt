package pt.umaia.cesto.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import pt.umaia.cesto.data.model.Alteracao
import pt.umaia.cesto.data.model.Membro
import pt.umaia.cesto.data.model.Produto
import pt.umaia.cesto.data.model.TipoAlteracao

class MensagemSmsTest {

    private val chave = "CHAVE234CHAVE234CHAVE234CHAVE234"
    private val app = "iyUyGEctPD/"
    private val uid = "aB3dE6fG9hJ2kL5mN8pQ1rS4tU7v"
    private val pessoa2 = Membro(uid, "Pessoa 2", "912345678")
    private val leite = Produto(id = "p01", nome = "Leite Meio-Gordo 1L", preco = 0.89, emoji = "🥛")

    private val catalogo = mapOf(leite.id to leite)

    private fun alteracao(id: String, tipo: TipoAlteracao = TipoAlteracao.ADICIONAR, vistos: List<String> = emptyList()): Alteracao {
        val comProduto = tipo == TipoAlteracao.ADICIONAR || tipo == TipoAlteracao.MARCAR
        return Alteracao(
            id = id, codigo = "K7MP2Q", produtoId = "p01", tipo = tipo, autor = uid, autorNome = "Pessoa 2",
            hora = 1_798_000_123_456, vistos = vistos,
            nome = if (comProduto) leite.nome else "", emoji = if (comProduto) leite.emoji else "",
            preco = if (comProduto) leite.preco else 0.0, quantidade = if (comProduto) 12 else 0,
        )
    }

    private fun escrever(vararg alteracoes: Alteracao) =
        checkNotNull(escreverAlteracoes("K7MP2Q", uid, alteracoes.toList(), chave, app, catalogo))

    private fun ids(quantos: Int) = (0 until quantos).map { "AAAAAA" + LETRAS[it / 32] + LETRAS[it % 32] }

    @Test
    fun `cada tipo de alteracao vai por SMS e chega igual`() {
        val vistos = mapOf(TipoAlteracao.DESMARCAR to ids(1), TipoAlteracao.REMOVER to ids(3))
        for (tipo in TipoAlteracao.entries) {
            val original = alteracao("BCDEFG23", tipo, vistos[tipo].orEmpty())

            val lido = checkNotNull(lerSms(escrever(original).texto, "K7MP2Q", chave))

            assertTrue(uid.startsWith(lido.autor))
            assertEquals(listOf(original), lido.alteracoes.map { completar(it, pessoa2, leite) })
        }
    }

    @Test
    fun `o SMS cabe em 140 bytes e acaba com o codigo da app`() {
        val sms = escrever(*ids(20).map { alteracao(it) }.toTypedArray())

        assertTrue(sms.texto.toByteArray().size <= 140)
        assertTrue(sms.texto.endsWith("\n$app"))
    }

    @Test
    fun `varias alteracoes vao no mesmo SMS e as que nao cabem ficam para o seguinte`() {
        val todas = ids(6).map { alteracao(it) }

        val primeiro = escrever(*todas.toTypedArray())
        val segundo = escrever(*todas.filter { it.id !in primeiro.ids }.toTypedArray())

        assertTrue(primeiro.ids.size in 3..5)
        assertEquals(todas.map { it.id }, primeiro.ids + segundo.ids)
        assertEquals(primeiro.ids, lerSms(primeiro.texto, "K7MP2Q", chave)?.alteracoes?.map { it.id })
    }

    @Test
    fun `uma alteracao grande demais nao prende as outras`() {
        val enorme = alteracao("BBBBBBBB", TipoAlteracao.REMOVER, vistos = ids(20))

        assertFalse(cabeNumSms(enorme))
        assertTrue(cabeNumSms(alteracao("CCCCCCCC")))
        assertEquals(listOf("CCCCCCCC"), escrever(enorme, alteracao("CCCCCCCC")).ids)
        assertNull(escreverAlteracoes("K7MP2Q", uid, listOf(enorme), chave, app, catalogo))
    }

    @Test
    fun `um SMS mudado pelo caminho e recusado`() {
        val texto = escrever(alteracao("BCDEFG23")).texto
        val assinado = texto.substringBefore("\n")
        assertNotNull(lerSms(texto, "K7MP2Q", chave))

        for (i in assinado.indices) {
            val troca = if (assinado[i] == 'A') 'B' else 'A'
            assertNull("letra $i", lerSms(texto.replaceRange(i, i + 1, troca.toString()), "K7MP2Q", chave))
        }
    }

    @Test
    fun `um SMS com outra chave ou de outra lista e recusado`() {
        val texto = escrever(alteracao("BCDEFG23")).texto
        assertNotNull(lerSms(texto, "K7MP2Q", chave))

        assertNull(lerSms(texto, "K7MP2Q", "OUTRA234OUTRA234OUTRA234OUTRA234"))
        assertNull(lerSms(texto, "XYZ234", chave))
        assertNull(lerSms("Ganhaste um telemóvel!\n$app", "K7MP2Q", chave))
        assertNull(lerSms("", "K7MP2Q", chave))
    }

    @Test
    fun `o recibo leva os identificadores e nao se confunde com alteracoes`() {
        val texto = escreverRecibo("K7MP2Q", uid, ids(4), chave, app)

        val lido = checkNotNull(lerSms(texto, "K7MP2Q", chave))

        assertEquals(ids(4), lido.recibos)
        assertEquals(emptyList<Alteracao>(), lido.alteracoes)
        assertTrue(texto.toByteArray().size <= 140)
    }

    @Test
    fun `sem saber que produto e nao inventa um nome`() {
        fun lida(tipo: TipoAlteracao) =
            checkNotNull(lerSms(escrever(alteracao("BCDEFG23", tipo)).texto, "K7MP2Q", chave)).alteracoes.single()

        assertNull(completar(lida(TipoAlteracao.ADICIONAR), pessoa2, null))
        assertNull(completar(lida(TipoAlteracao.MARCAR), pessoa2, null))
        assertNotNull(completar(lida(TipoAlteracao.DESMARCAR), pessoa2, null))
    }

    private fun idaEVolta(original: Alteracao, produto: Produto?): Alteracao? {
        assertTrue(cabeNumSms(original))
        val texto = escrever(original).texto
        assertTrue(texto.all { it.code < 128 })
        return completar(checkNotNull(lerSms(texto, "K7MP2Q", chave)).alteracoes.single(), pessoa2, produto)
    }

    @Test
    fun `um artigo vosso leva o nome e o preco no SMS`() {
        for ((nome, preco) in listOf("Fraldas" to 8.99, "Pão de alho à Zé (2×)" to 0.0, "Zz 100% puré" to 1234.5)) {
            val original = alteracao("BCDEFG23").copy(produtoId = idDoArtigo(nome), nome = nome, preco = preco, emoji = "")
            assertEquals(original, idaEVolta(original, null))
            val marcado = original.copy(tipo = TipoAlteracao.MARCAR)
            assertEquals(marcado, idaEVolta(marcado, null))
        }
    }

    @Test
    fun `um nome normal de 30 letras cabe mesmo quando se muda`() {
        val nome = "Pão de forma sem côdea integral"
            .take(30)
        val original = alteracao("BCDEFG23", vistos = ids(1)).copy(produtoId = idDoArtigo(nome), nome = nome, preco = 12.99, emoji = "")
        assertEquals(original, idaEVolta(original, null))
    }

    @Test
    fun `um preco mudado vai no SMS e o do catalogo nao`() {
        val mudado = alteracao("BCDEFG23", vistos = ids(1)).copy(preco = 0.95)
        assertEquals(mudado, idaEVolta(mudado, leite))
        assertTrue(escrever(mudado).texto.length > escrever(alteracao("BCDEFG23", vistos = ids(1))).texto.length)
    }

    @Test
    fun `cada lista tem uma chave diferente que as regras aceitam`() {
        assertEquals(32, novaChaveSms().length)
        assertNotEquals(novaChaveSms(), novaChaveSms())
    }
}

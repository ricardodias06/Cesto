package pt.umaia.cesto.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import pt.umaia.cesto.data.model.Alteracao
import pt.umaia.cesto.data.model.TipoAlteracao

class FilaTest {

    private val p1 = "uid-pessoa-1"
    private val p2 = "uid-pessoa-2"
    private val lista = "ABC234"

    private fun alteracao(id: String, tipo: TipoAlteracao, autor: String, quantidade: Int = 1, hora: Long = 1) =
        Alteracao(
            id = id, codigo = lista, produtoId = "p17", tipo = tipo,
            autor = autor, autorNome = if (autor == p1) "Pessoa 1" else "Pessoa 2", hora = hora,
            nome = "Leite", emoji = "🥛", preco = 0.89, quantidade = quantidade,
        )

    private val adicao = alteracao("AAAAAAAA", TipoAlteracao.ADICIONAR, p1, quantidade = 3)
    private val minha = alteracao("BBBBBBBB", TipoAlteracao.MARCAR, p1, quantidade = 3, hora = 2)
    private val daOutra = alteracao("CCCCCCCC", TipoAlteracao.MARCAR, p2, quantidade = 3, hora = 3)

    private fun item(vararg alteracoes: Alteracao) = juntar(alteracoes.toList()).single()

    @Test
    fun `o id de uma alteracao tem 8 caracteres aceites pelas regras`() {
        repeat(200) { assertTrue(novoId().matches(Regex("[A-Z2-9]{8}"))) }
    }

    @Test
    fun `marcar leva os dados do produto e a quantidade`() {
        val marcacao = marcacao(item(adicao), lista, p2, "Pessoa 2", "DDDDDDDD", hora = 9)

        assertEquals(alteracao("DDDDDDDD", TipoAlteracao.MARCAR, p2, quantidade = 3, hora = 9), marcacao)
    }

    @Test
    fun `desmarcar com os dois no carrinho so tira a minha marcacao`() {
        val todas = listOf(adicao, minha, daOutra)

        val alteracao = desmarcacao(item(*todas.toTypedArray()), todas, lista, p1, "Pessoa 1", "DDDDDDDD", hora = 9)

        assertEquals(listOf("BBBBBBBB"), alteracao.vistos)
        assertEquals(mapOf(p2 to "Pessoa 2"), juntar(todas + alteracao).single().noCarrinho)
    }

    @Test
    fun `desmarcar o que so a outra pessoa marcou tira a marcacao dela`() {
        val todas = listOf(adicao, daOutra)

        val alteracao = desmarcacao(item(*todas.toTypedArray()), todas, lista, p1, "Pessoa 1", "DDDDDDDD", hora = 9)

        assertFalse(juntar(todas + alteracao).single().apanhado)
    }

    @Test
    fun `remover anula tudo o que se via do produto`() {
        val todas = listOf(adicao, minha, daOutra)

        val alteracao = remocao(item(*todas.toTypedArray()), lista, p1, "Pessoa 1", "DDDDDDDD", hora = 9)

        assertTrue(juntar(todas + alteracao).isEmpty())
    }

    @Test
    fun `uma alteracao vai a Firebase e volta igual`() {
        val marcar = daOutra
        val desmarcar = Alteracao(
            id = "DDDDDDDD", codigo = lista, produtoId = "p17", tipo = TipoAlteracao.DESMARCAR,
            autor = p1, autorNome = "Pessoa 1", hora = 9, vistos = listOf("BBBBBBBB", "CCCCCCCC"),
        )

        for (original in listOf(marcar, desmarcar)) {
            assertEquals(original, daFirebase(lista, original.id, paraFirebase(original)))
        }
    }

    @Test
    fun `a Firebase devolve os precos certos sem casas decimais e le-se na mesma`() {
        val campos = paraFirebase(adicao) + mapOf("preco" to 2L, "quantidade" to 3L)

        val lida = daFirebase(lista, "AAAAAAAA", campos)

        assertEquals(2.0, lida!!.preco, 0.0)
        assertEquals(3, lida.quantidade)
    }

    @Test
    fun `uma alteracao que a app nao conhece ou incompleta e ignorada`() {
        assertNull(daFirebase(lista, "AAAAAAAA", paraFirebase(adicao) + ("tipo" to "VOAR")))
        assertNull(daFirebase(lista, "AAAAAAAA", paraFirebase(adicao) - "autor"))
    }

    @Test
    fun `so se manda recibo do que e da outra pessoa e ainda nao tem recibo`() {
        val terceira = alteracao("DDDDDDDD", TipoAlteracao.MARCAR, p2)

        val leitura = lerServidor(p1, listOf(minha, daOutra, terceira), mapOf("DDDDDDDD" to setOf(p1)))

        assertEquals(listOf("CCCCCCCC"), leitura.recibosEmFalta)
    }

    @Test
    fun `a minha alteracao so conta como vista com o recibo de outra pessoa`() {
        val recibos = mapOf("AAAAAAAA" to setOf(p1), "BBBBBBBB" to setOf(p2))

        val leitura = lerServidor(p1, listOf(adicao, minha, daOutra), recibos)

        assertEquals(listOf("BBBBBBBB"), leitura.vistasPeloOutro)
    }

    @Test
    fun `no ecra aparece o meu carrinho primeiro`() {
        val todas = item(adicao, minha, daOutra)

        assertEquals("Pessoa 1", paraEcra(todas, lista, p1).apanhadoNome)
        assertEquals("Pessoa 2", paraEcra(todas, lista, p2).apanhadoNome)
        assertEquals(p2, paraEcra(item(adicao, daOutra), lista, p1).apanhadoPor)
        assertFalse(paraEcra(item(adicao), lista, p1).apanhado)
    }

    @Test
    fun `no ecra o preco e a quantidade contam para o total`() {
        assertEquals(2.67, paraEcra(item(adicao), lista, p1).subtotal, 0.001)
    }
}

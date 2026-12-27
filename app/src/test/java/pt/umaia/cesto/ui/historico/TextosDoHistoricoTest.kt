package pt.umaia.cesto.ui.historico

import org.junit.Assert.assertEquals
import org.junit.Test
import pt.umaia.cesto.data.model.Depois
import pt.umaia.cesto.data.model.Gesto
import java.util.Calendar

class TextosDoHistoricoTest {

    private fun momento(ano: Int, mes: Int, dia: Int, horas: Int, minutos: Int): Long =
        Calendar.getInstance().apply {
            clear()
            set(ano, mes - 1, dia, horas, minutos)
        }.timeInMillis

    private val agora = momento(2027, 1, 1, 0, 10)

    @Test
    fun `hoje ontem e um dia antigo`() {
        assertEquals("Hoje", textoDoDia(momento(2027, 1, 1, 0, 1), agora))
        assertEquals("Ontem", textoDoDia(momento(2026, 12, 31, 23, 59), agora))
        assertEquals("30 de dezembro", textoDoDia(momento(2026, 12, 30, 23, 59), agora))
        assertEquals("5 de março", textoDoDia(momento(2026, 3, 5, 9, 0), agora))
    }

    @Test
    fun `relogio do outro adiantado nao diz um dia errado`() {
        assertEquals("2 de janeiro", textoDoDia(momento(2027, 1, 2, 0, 5), agora))
    }

    @Test
    fun `horas com dois algarismos`() {
        assertEquals("09:05", textoDaHora(momento(2026, 12, 30, 9, 5)))
    }

    @Test
    fun `quem tirou e quando`() {
        assertEquals("Tiraste hoje às 00:01", textoDeQuemTirou(null, momento(2027, 1, 1, 0, 1), agora))
        assertEquals("Pessoa 1 tirou ontem às 21:15", textoDeQuemTirou("Pessoa 1", momento(2026, 12, 31, 21, 15), agora))
        assertEquals("Tiraste a 30 de dezembro às 08:00", textoDeQuemTirou(null, momento(2026, 12, 30, 8, 0), agora))
    }

    @Test
    fun `cada gesto comigo e com outra pessoa`() {
        val eu = Gesto.entries.map { textoDoGesto(it, null) }
        val outra = Gesto.entries.map { textoDoGesto(it, "Pessoa 1") }
        assertEquals(listOf("Juntaste", "Apanhaste", "Desmarcaste", "Removeste", "Repuseste", "Mudaste"), eu)
        assertEquals(
            listOf(
                "Pessoa 1 juntou", "Pessoa 1 apanhou", "Pessoa 1 desmarcou", "Pessoa 1 removeu", "Pessoa 1 repôs",
                "Pessoa 1 mudou",
            ),
            outra,
        )
    }

    @Test
    fun `a mudanca diz so o que mudou`() {
        assertEquals("para 4", textoDaMudanca(Depois(4, null, null)))
        assertEquals("para 4, a 0,95 €", textoDaMudanca(Depois(4, null, 0.95)))
        assertEquals("para 0,95 € cada", textoDaMudanca(Depois(null, null, 0.95)))
        assertEquals("e ficou sem preço", textoDaMudanca(Depois(null, null, 0.0)))
        assertEquals("para “Fraldas T4”", textoDaMudanca(Depois(null, "Fraldas T4", null)))
        assertEquals("para “Fraldas T4”, para 2, sem preço", textoDaMudanca(Depois(2, "Fraldas T4", 0.0)))
    }
}

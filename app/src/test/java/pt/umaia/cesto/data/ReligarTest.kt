package pt.umaia.cesto.data

import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class ReligarTest {

    private fun vezes(vararg internet: Boolean, ligado: Boolean = false): Int = runBlocking {
        var vezes = 0
        religar(flowOf(*internet.toTypedArray()), ligado = { ligado }, ligar = { vezes++ })
        vezes
    }

    @Test
    fun `quando a internet volta liga-se logo`() {
        assertEquals(1, vezes(true, false, true))
        assertEquals(1, vezes(false, true))
        assertEquals(2, vezes(false, true, false, true))
    }

    @Test
    fun `ao abrir a app com internet nao mexe na ligacao`() {
        assertEquals(0, vezes(true, true))
    }

    @Test
    fun `sem internet nao tenta`() {
        assertEquals(0, vezes(true, false))
    }

    @Test
    fun `se a Firebase ja se ligou sozinha nao mexe`() {
        assertEquals(0, vezes(false, true, ligado = true))
    }
}

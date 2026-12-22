package pt.umaia.cesto.data

import kotlinx.coroutines.flow.Flow

suspend fun religar(internet: Flow<Boolean>, ligado: suspend () -> Boolean, ligar: () -> Unit) {
    var houveCorte = false
    internet.collect { ha ->
        if (!ha) {
            houveCorte = true
        } else if (houveCorte) {
            houveCorte = false
            if (!ligado()) ligar()
        }
    }
}

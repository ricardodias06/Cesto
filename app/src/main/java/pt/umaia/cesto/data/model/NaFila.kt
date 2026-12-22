package pt.umaia.cesto.data.model

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class Chegada { NO_TELEMOVEL, NO_SERVIDOR, NO_OUTRO }

enum class Sms { NAO, ENVIADO, CHEGOU }

@Entity(tableName = "fila", indices = [Index(value = ["codigo", "id"], unique = true)])
data class NaFila(
    @PrimaryKey(autoGenerate = true) val ordem: Long = 0,
    @Embedded val alteracao: Alteracao,
    val chegada: Chegada,
    @ColumnInfo(defaultValue = "NAO") val sms: Sms = Sms.NAO,
)

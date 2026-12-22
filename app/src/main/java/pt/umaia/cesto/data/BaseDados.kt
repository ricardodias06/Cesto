package pt.umaia.cesto.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow
import pt.umaia.cesto.data.model.ItemLista
import pt.umaia.cesto.data.model.NaFila

@Dao
interface ItensDao {

    @Query("SELECT * FROM itens WHERE codigo = :codigo ORDER BY produtoId")
    fun daLista(codigo: String): Flow<List<ItemLista>>

    @Query("SELECT * FROM itens WHERE codigo = :codigo AND produtoId = :produtoId")
    suspend fun um(codigo: String, produtoId: String): ItemLista?

    @Query("DELETE FROM itens WHERE codigo = :codigo")
    suspend fun apagarLista(codigo: String)

    @Insert
    suspend fun inserir(itens: List<ItemLista>)

    @Transaction
    suspend fun substituir(codigo: String, itens: List<ItemLista>) {
        apagarLista(codigo)
        inserir(itens)
    }
}

@Dao
interface FilaDao {

    @Query("SELECT * FROM fila WHERE codigo = :codigo ORDER BY ordem")
    fun daLista(codigo: String): Flow<List<NaFila>>

    @Query("SELECT DISTINCT codigo FROM fila WHERE chegada = 'NO_TELEMOVEL'")
    fun listasPorEnviar(): Flow<List<String>>

    @Query("SELECT * FROM fila WHERE codigo = :codigo AND chegada = 'NO_TELEMOVEL' ORDER BY ordem LIMIT 1")
    fun maisAntigaPorEnviar(codigo: String): Flow<NaFila?>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun guardar(alteracoes: List<NaFila>): List<Long>

    @Query("UPDATE fila SET chegada = 'NO_SERVIDOR' WHERE codigo = :codigo AND id = :id AND chegada = 'NO_TELEMOVEL'")
    suspend fun chegouAoServidor(codigo: String, id: String)

    @Query("UPDATE fila SET chegada = 'NO_OUTRO' WHERE codigo = :codigo AND id = :id")
    suspend fun chegouAoOutro(codigo: String, id: String)

    @Query("SELECT id FROM fila WHERE codigo = :codigo AND chegada != 'NO_OUTRO'")
    suspend fun porConfirmar(codigo: String): List<String>

    @Query("SELECT * FROM fila WHERE codigo = :codigo AND chegada = 'NO_TELEMOVEL' AND sms = 'NAO' ORDER BY ordem")
    fun porEnviarPorSms(codigo: String): Flow<List<NaFila>>

    @Query("UPDATE fila SET sms = 'ENVIADO' WHERE codigo = :codigo AND id IN (:ids) AND sms = 'NAO'")
    suspend fun saiuPorSms(codigo: String, ids: List<String>)

    @Query("UPDATE fila SET sms = 'CHEGOU' WHERE codigo = :codigo AND id IN (:ids) AND autor = :uid AND sms != 'CHEGOU'")
    suspend fun chegouPorSms(codigo: String, uid: String, ids: List<String>): Int

    @Query("DELETE FROM fila WHERE codigo = :codigo AND chegada != 'NO_TELEMOVEL'")
    suspend fun apagarEnviadas(codigo: String)
}

class Conversores {

    @TypeConverter
    fun paraTexto(ids: List<String>): String = ids.joinToString(",")

    @TypeConverter
    fun paraLista(texto: String): List<String> = texto.split(",").filter { it.isNotEmpty() }
}

@Database(entities = [ItemLista::class, NaFila::class], version = 3, exportSchema = false)
@TypeConverters(Conversores::class)
abstract class BaseDados : RoomDatabase() {
    abstract fun itens(): ItensDao
    abstract fun fila(): FilaDao
}

val DE_1_PARA_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `fila` (`ordem` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`chegada` TEXT NOT NULL, `id` TEXT NOT NULL, `codigo` TEXT NOT NULL, `produtoId` TEXT NOT NULL, " +
                "`tipo` TEXT NOT NULL, `autor` TEXT NOT NULL, `autorNome` TEXT NOT NULL, `hora` INTEGER NOT NULL, " +
                "`nome` TEXT NOT NULL, `emoji` TEXT NOT NULL, `preco` REAL NOT NULL, " +
                "`quantidade` INTEGER NOT NULL, `vistos` TEXT NOT NULL)"
        )
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_fila_codigo_id` ON `fila` (`codigo`, `id`)")
    }
}

val DE_2_PARA_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `fila` ADD COLUMN `sms` TEXT NOT NULL DEFAULT 'NAO'")
    }
}

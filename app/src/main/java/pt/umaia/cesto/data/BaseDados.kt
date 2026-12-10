package pt.umaia.cesto.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
import pt.umaia.cesto.data.model.ItemLista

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

@Database(entities = [ItemLista::class], version = 1, exportSchema = false)
abstract class BaseDados : RoomDatabase() {
    abstract fun itens(): ItensDao
}

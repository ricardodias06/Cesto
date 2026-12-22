package pt.umaia.cesto

import android.app.Application
import androidx.room.Room
import com.google.firebase.Firebase
import com.google.firebase.database.database
import pt.umaia.cesto.data.BaseDados
import pt.umaia.cesto.data.DE_1_PARA_2
import pt.umaia.cesto.data.DE_2_PARA_3

class CestoApp : Application() {

    val baseDados: BaseDados by lazy {
        Room.databaseBuilder(this, BaseDados::class.java, "cesto.db")
            .addMigrations(DE_1_PARA_2, DE_2_PARA_3)
            .build()
    }

    override fun onCreate() {
        super.onCreate()
        Firebase.database.setPersistenceEnabled(true)
    }
}

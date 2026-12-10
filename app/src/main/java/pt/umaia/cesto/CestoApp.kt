package pt.umaia.cesto

import android.app.Application
import androidx.room.Room
import com.google.firebase.Firebase
import com.google.firebase.database.database
import pt.umaia.cesto.data.BaseDados

class CestoApp : Application() {

    val baseDados: BaseDados by lazy {
        Room.databaseBuilder(this, BaseDados::class.java, "cesto.db").build()
    }

    override fun onCreate() {
        super.onCreate()
        Firebase.database.setPersistenceEnabled(true)
    }
}

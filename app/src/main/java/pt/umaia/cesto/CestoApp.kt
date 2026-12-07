package pt.umaia.cesto

import android.app.Application
import com.google.firebase.Firebase
import com.google.firebase.database.database

class CestoApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Firebase.database.setPersistenceEnabled(true)
    }
}

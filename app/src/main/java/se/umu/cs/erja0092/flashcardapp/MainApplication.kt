package se.umu.cs.erja0092.flashcardapp

import android.app.Application
import androidx.room.Room
import se.umu.cs.erja0092.flashcardapp.db.CardDataDatabase

class MainApplication : Application() {

    companion object {
        lateinit var cardDataDatabase: CardDataDatabase
    }

    /**
     * Ensures the database is set up only once during the application lifecycle
     */
    override fun onCreate() {
        super.onCreate()
        cardDataDatabase = Room.databaseBuilder(
            applicationContext,
            CardDataDatabase::class.java,
            CardDataDatabase.NAME
        ).build()
    }

}
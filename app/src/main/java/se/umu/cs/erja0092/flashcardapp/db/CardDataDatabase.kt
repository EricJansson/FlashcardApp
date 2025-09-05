package se.umu.cs.erja0092.flashcardapp.db

import androidx.room.Database
import androidx.room.RoomDatabase
import se.umu.cs.erja0092.flashcardapp.CardData
import se.umu.cs.erja0092.flashcardapp.LessonData

/**
 * Main database configuration. Based on the Room persistence library
 */
@Database(entities = [CardData::class, LessonData::class], version = 1)
abstract class CardDataDatabase : RoomDatabase() {

    companion object {
        const val NAME = "CardData_DB"
    }

    abstract fun getCardDataDao() : CardDataDao
    abstract fun getLessonDao() : LessonDao
}

package se.umu.cs.erja0092.flashcardapp.db

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import se.umu.cs.erja0092.flashcardapp.CardData


/**
 * All database related calls in the database.
 * In the table with the cards (flashcards)
 */
@Dao
interface CardDataDao {

    @Query("SELECT * FROM CARDS")
    fun getAllCards() : LiveData<List<CardData>>

    @Query("SELECT * FROM CARDS where lessonId = :lessonId ORDER BY id DESC")
    fun getAllLessonCards(lessonId: Int): LiveData<List<CardData>>

    @Query("SELECT * FROM CARDS where id = :id")
    fun getCard(id: Int): LiveData<CardData>

    @Query("SELECT * FROM CARDS WHERE lessonId = :lessonId ORDER BY id DESC LIMIT 1")
    fun getLatestCreatedCard(lessonId: Int): LiveData<CardData>

    @Insert
    fun addCard(card : CardData): Long

    @Update
    fun updateCard(card: CardData)

    @Query("Delete FROM CARDS where id = :id")
    fun deleteCard(id : Int)

    @Query("Delete FROM CARDS where lessonId = :lessonId")
    fun deleteLessonCards(lessonId: Int)

}


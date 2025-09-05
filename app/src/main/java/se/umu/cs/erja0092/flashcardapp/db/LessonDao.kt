package se.umu.cs.erja0092.flashcardapp.db

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import se.umu.cs.erja0092.flashcardapp.CardData
import se.umu.cs.erja0092.flashcardapp.LessonData


/**
 * All database related calls in the database.
 * In the table with the lesson data
 */
@Dao
interface LessonDao {

    @Query("SELECT * FROM LESSONS")
    fun getAllLessons() : LiveData<List<LessonData>>

    @Query("SELECT * FROM LESSONS WHERE lessonId = :id")
    fun getLesson(id: Int): LiveData<LessonData>

    @Query("SELECT * FROM LESSONS WHERE lessonId = (SELECT MAX(lessonId) FROM LESSONS)")
    fun getNewestLesson(): LiveData<LessonData>

    @Insert
    fun addLesson(lesson : LessonData): Long

    @Update
    fun updateLesson(lesson: LessonData)

    @Query("Delete FROM LESSONS where lessonId = :lessonId")
    fun deleteLesson(lessonId : Int)

}

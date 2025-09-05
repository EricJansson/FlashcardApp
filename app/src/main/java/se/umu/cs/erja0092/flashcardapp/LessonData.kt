package se.umu.cs.erja0092.flashcardapp

import androidx.room.Entity
import androidx.room.PrimaryKey

// The structure of a lesson object used throughout the app and stored in the database.
@Entity(tableName = "lessons")
data class LessonData(
    val title: String,
    val description: String,
    val timesTaken: Int,
    val grade: Int,
    @PrimaryKey(autoGenerate = true)
    val lessonId: Int
)

// Default lists available the first time the app is downloaded.
val defaultLesson1 = LessonData(
    "Learning Swedish",
    "Simple beginner questions from Swedish to English.",
    0,
    0,
    0
)

val defaultLesson2 = LessonData(
    "Worldwide capitals",
    "Learn what country has the corresponding capital. The countries varies from all over the world.",
    0,
    0,
    0
)

val defaultLesson3 = LessonData(
    "Math questions",
    "Simple multiplication",
    0,
    0,
    0
)
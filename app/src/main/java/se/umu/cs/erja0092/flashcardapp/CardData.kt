package se.umu.cs.erja0092.flashcardapp

import androidx.room.Entity
import androidx.room.PrimaryKey

// The structure of a flashcard object used throughout the app and stored in the database.
@Entity(tableName = "cards")
data class CardData(
    var question: String,
    var answer: String,
    val lessonId: Int,
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
)

// Default flashcards for lists available the first time the app is downloaded.
val defaultList1 = listOf(
    CardData(
        "Vad heter du?",
        "What's your name?",
        1
    ),
    CardData(
        "Var kommer du ifrån?",
        "Where are you from?",
        1
    ),
    CardData(
        "Hur gammal är du?",
        "How old are you?",
        1
    ),
    CardData(
        "Var bor du?",
        "Where do you live?",
        1
    ),
    CardData(
        "Talar du engelska?",
        "Do you speak English?",
        1
    ),
    CardData(
        "Vad är klockan?",
        "What time is it?",
        1
    ),
    CardData(
        "Var är toaletten?",
        "Where is the bathroom?",
        1
    ),
    CardData(
        "Kan du hjälpa mig?",
        "Can you help me?",
        1
    )
)

val defaultList2 = listOf(
    CardData(
        "Sweden",
        "Stockholm",
        2
    ),
    CardData(
        "Norway",
        "Oslo",
        2
    ),
    CardData(
        "Denmark",
        "Copenhagen",
        2
    ),
    CardData(
        "Finland",
        "Helsinki",
        2
    ),
    CardData(
        "Germany",
        "Berlin",
        2
    ),
    CardData(
        "France",
        "Paris",
        2
    ),
    CardData(
        "Spain",
        "Madrid",
        2
    ),
    CardData(
        "Italy",
        "Rome",
        2
    )
)


val defaultList3 = listOf(
    CardData(
        "7 x 6",
        "42",
        3
    ),
    CardData(
        "9 x 4",
        "36",
        3
    ),
    CardData(
        "8 x 5",
        "40",
        3
    ),
    CardData(
        "8 x 8",
        "64",
        3
    ),
    CardData(
        "7 x 2",
        "14",
        3
    ),
    CardData(
        "9 x 9",
        "81",
        3
    )
)

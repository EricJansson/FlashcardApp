package se.umu.cs.erja0092.flashcardapp

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.LiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.motionSensorStatus
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.showCorrectWrongButtons
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.showQuestion
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.viewModelActiveCardId
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.viewModelActiveLessonId
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.viewModelEditingData
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.viewModelLessonRepeats
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.viewModelRandomizeLesson
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.viewModelSwapAnswer
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.viewModelTitle
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.viewModelDescription
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.viewModelCardAmount
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.viewModelCorrectAmount
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.viewModelDuration
import se.umu.cs.erja0092.flashcardapp.db.LessonDao

class CardViewModel(val savedStateHandle: SavedStateHandle) : ViewModel() {
    var game = ActiveLessonLogic(this)
    // Used to check saveStateHandler value (Illegal length)
    val invalidText = "........................................................................................................."

    /**
     * Checks if the game has been initialized.
     * @return true if the game is initialized, false otherwise.
     */
    fun isGameInit(): Boolean {
        return game != null
    }

    /**
     * Flips the current card, toggling between showing the question and the answer.
     */
    fun flipCard() {
        showCorrectWrongButtons.value = true
        showQuestion.value = !showQuestion.value
    }

    // Data Access Objects for interacting with the database
    val cardDataDao = MainApplication.cardDataDatabase.getCardDataDao()
    val lessonDao = MainApplication.cardDataDatabase.getLessonDao()

    // State variables for managing lesson and card properties
    var motionSensorOn by motionSensorStatus
    var editingData by viewModelEditingData
    var activeLessonId by viewModelActiveLessonId
    var activeCardId by viewModelActiveCardId

    // States for Active lesson
    var lessonRepeats by viewModelLessonRepeats
    var randomizeLesson by viewModelRandomizeLesson
    var swapAnswer by viewModelSwapAnswer
    var title by viewModelTitle
    var description by viewModelDescription
    var cardAmount by viewModelCardAmount
    var correctAmount by viewModelCorrectAmount
    var duration by viewModelDuration

    // LiveData objects for observing database changes
    var currentLesson: LiveData<LessonData> = lessonDao.getLesson(activeLessonId)
    var currentCard : LiveData<CardData> = cardDataDao.getCard(activeCardId)
    var newestLesson : LiveData<LessonData> = lessonDao.getNewestLesson()
    var currentCardDataList : LiveData<List<CardData>> = cardDataDao.getAllLessonCards(activeLessonId)
    var lessonDataList : LiveData<List<LessonData>> = lessonDao.getAllLessons()

    /**
     * Creates a new lesson with the specified title and description and adds it to the database.
     * @param title The title of the new lesson.
     * @param description The description of the new lesson.
     */
    fun createLesson(title: String, description: String) {
        viewModelScope.launch(Dispatchers.IO) {
            activeLessonId = lessonDao.addLesson(LessonData(
                title = title,
                description = description,
                0,
                0,
                0
            )).toInt()
        }
    }

    /**
     * Deletes a lesson and all its associated cards from the database.
     * @param lessonId The ID of the lesson to be deleted.
     */
    fun deleteLesson(lessonId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            cardDataDao.deleteLessonCards(lessonId)
            lessonDao.deleteLesson(lessonId)
        }
    }

    /**
     * Updates the current card list based on a lessonId.
     * @param lessonId The ID of the lesson whose cards are to be gathered.
     */
    fun updateCurrentCardList(lessonId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            currentCardDataList = cardDataDao.getAllLessonCards(lessonId)
        }
    }

    /**
     * Updates the specified lesson's data in the database.
     * @param lessonData The updated lesson data to be saved.
     */
    fun updateLesson(lessonData: LessonData) {
        viewModelScope.launch(Dispatchers.IO) {
            lessonDao.updateLesson(lessonData)
        }
    }

    /**
     * Updates the current lesson variable to reflect the lesson ID.
     * @param activeLessonId The ID of the lesson to be set as the current lesson.
     */
    fun updateCurrentLesson(activeLessonId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            currentLesson = lessonDao.getLesson(activeLessonId)
        }
    }

    /**
     * Adds a new card with the given question and answer to the specified lesson.
     * @param question The question text of the card.
     * @param answer The answer text of the card.
     * @param lessonId The ID of the lesson the card belongs to.
     */
    fun addCard(question: String, answer: String, lessonId: Int){
        viewModelScope.launch(Dispatchers.IO) {
            val cardId = cardDataDao.addCard(CardData(question = question, answer = answer, lessonId = lessonId))
        }
    }

    /**
     * Deletes a card with the specified ID from the database.
     * @param id The ID of the card to be deleted.
     */
    fun deleteCard(id : Int) {
        viewModelScope.launch(Dispatchers.IO) {
            cardDataDao.deleteCard(id)
        }
    }

    /**
     * Updates an existing card in the database.
     * @param cardData The updated card data to be saved.
     */
    fun updateCard(cardData: CardData) {
        viewModelScope.launch(Dispatchers.IO) {
            cardDataDao.updateCard(cardData)
        }
    }

    /**
     * Initializes a default lesson with a list of cards, adding both the lesson and the cards to the database.
     * @param title The title of the lesson.
     * @param description The description of the lesson.
     * @param listOfCards The list of cards to be added to the lesson.
     */
    fun initDefaultLessonWithCards(title: String, description: String, listOfCards: List<CardData>) {
        viewModelScope.launch(Dispatchers.IO) {
             val lessonNum = lessonDao.addLesson(LessonData(
                title = title,
                description = description,
                0,
                0,
                0
            )).toInt()
            for (card in listOfCards) {
                val cardId = cardDataDao.addCard(CardData(question = card.question, answer = card.answer, lessonId = lessonNum))
            }
            activeLessonId = lessonNum
            Log.e("debug","LessonId: $activeLessonId")
        }
    }

    /**
     * Initializes the database with predefined default lessons and their respective cards.
     * Adds the first, second, and third default lesson sets to the database.
     */
    fun initializeDatabase() {
            // Add first default list
        initDefaultLessonWithCards(defaultLesson1.title, defaultLesson1.description, defaultList1)
            // Add second default list
        initDefaultLessonWithCards(defaultLesson2.title, defaultLesson2.description, defaultList2)
            // Add third default list
        initDefaultLessonWithCards(defaultLesson3.title, defaultLesson3.description, defaultList3)
    }
}
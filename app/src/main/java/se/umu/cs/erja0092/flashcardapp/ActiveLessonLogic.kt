package se.umu.cs.erja0092.flashcardapp

import android.util.Log
import androidx.lifecycle.LiveData
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.activeLessonLogicActive
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.activeLessonLogicCardList
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.activeLessonLogicCorrectAnswers
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.activeLessonLogicCurrentCardIndex
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.activeLessonLogicTotalCards
import kotlin.math.ceil
import kotlin.math.round

class ActiveLessonLogic(cardViewModel: CardViewModel) {
    var cardList by cardViewModel::activeLessonLogicCardList
    lateinit var currentCard: CardData

    var totalCards by cardViewModel::activeLessonLogicTotalCards
    var active by cardViewModel::activeLessonLogicActive
    var currentCardIndex by cardViewModel::activeLessonLogicCurrentCardIndex
    var correctAnswers by cardViewModel::activeLessonLogicCorrectAnswers

    fun correctAnswer() {
        correctAnswers.value++
    }

    /**
     * Handles the logic behind showing a new card and ending a lesson.
     */
    fun showNextCard(cardListArg: List<CardData>): Boolean {
        if (currentCardIndex.value + 1 >= this.cardList.value.size) {
            return true
        }
        currentCardIndex.value++
        currentCard = cardListArg[getCardByIndex(this.cardList.value, currentCardIndex.value)]
        return false
    }

    fun getCardByIndex(cardListArg: List<Int>, currentCardIndex: Int): Int {
        return cardListArg[currentCardIndex]
    }

    /**
     * Initializes the state of the Active lesson. Generates a random flashcard
     * list based on the parameters given. The cardList is a list of integers, used to
     * get the correct index from the List<CardData> from the database.
     * (This simplifies the handling of saveStateHandle)
     */
    fun initializeNewLesson(
        cardListData: List<CardData>,
        repeats: Int,
        randomize: Boolean,
        swapAnswer: Boolean
    ) {
        val tempCardList: List<Int> = List(cardListData.size) { it }
        val cardListLength = tempCardList.size
        this.totalCards.value = cardListLength * repeats
        val halfCardListLength = ceil((cardListLength.toDouble()/2))
        var returnList = mutableListOf<Int>()
        if (randomize) { // Will allow several copies of cards and not include some
            for (i in 0 until repeats * 2) {
                returnList.addAll(tempCardList.toList().shuffled().take(halfCardListLength.toInt()))
            }
            // Keep the list same size with or without randomize
            while (returnList.size > totalCards.value)
                returnList.removeLast()
        } else {
            for (i in 0 until repeats) {
                returnList.addAll(tempCardList.toList().shuffled().take(cardListLength))
            }
        }
        // The main product of this function: A list of integers, used a indexes for the lesson's flashcards.
        cardList.value = returnList.toMutableList()
        active.value = true
        if (cardListData.isNotEmpty()) {
            Log.e("debug", "cardListData.size: ${cardListData.size}")
            Log.e("debug", "returnList.size: ${returnList.size}")
            currentCard = cardListData[cardList.value[currentCardIndex.value]]
        }
        displayNewLesson(cardListData, repeats, randomize, swapAnswer)
        printList(cardList.value)
    }

    /**
    Visualizes the generated Card list from generateLessonCardList().
     */
    fun displayNewLesson(cardListArg: List<CardData>, repeats: Int, randomize: Boolean, swapAnswer: Boolean) {
        Log.i("debug", "   Generated List Data\n")
        Log.i("debug", "Repeats: $repeats, Randomize: $randomize, Swap answers and questions: $swapAnswer")
        Log.i("debug", "Number of cards: ${cardListArg.size}")
        for ((ii, card) in cardListArg.withIndex()) {
            Log.i("debug", "Element $ii ~ Q: ${card.question}, A: ${card.answer}")
        }
    }


    /**
     Visualizes the generated lists from generateLessonCardList().
     Shows the list of integers and what value is being presented at that moment.
     */
    fun printList(cardList: List<Int>, index: Int = -1) {
        Log.i("debug", "   CardList: ")
        var list = "["
        for (i in cardList) {
            list += " $i "
        }
        list += "]"
        if (index > -1) {
            list += "    Index: $index   (Value: ${cardList[index]})"
        }
        Log.i("debug", list)
    }

}
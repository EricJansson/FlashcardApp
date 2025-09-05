package se.umu.cs.erja0092.flashcardapp.GameStateExtensions

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import se.umu.cs.erja0092.flashcardapp.ActiveLessonLogic
import se.umu.cs.erja0092.flashcardapp.CardViewModel
import se.umu.cs.erja0092.flashcardapp.CardData

// All keys relation to the activeLessonLogic variables
private const val ACTIVE_LOGIC_CARD_LIST_KEY = "active_logic_card_list"
private const val ACTIVE_LOGIC_TOTAL_CARDS_KEY = "active_logic_total_cards"
private const val ACTIVE_LOGIC_ACTIVE_KEY = "active_logic_active"
private const val ACTIVE_LOGIC_CURRENT_CARD_INDEX_KEY = "active_logic_current_card_index"
private const val ACTIVE_LOGIC_CORRECT_ANSWERS_KEY = "active_logic_correct_answers"
private const val ACTIVE_LOGIC_LESSON_OVER_KEY = "active_logic_lesson_over"

/**
 * Reset all the savedStateHandles.
 * (Forget last saved state from the ActiveLessonLogic)
 */
fun CardViewModel.clearActiveLessonLogicState() {
    val keys = listOf(
        ACTIVE_LOGIC_CARD_LIST_KEY,
        ACTIVE_LOGIC_TOTAL_CARDS_KEY,
        ACTIVE_LOGIC_ACTIVE_KEY,
        ACTIVE_LOGIC_CURRENT_CARD_INDEX_KEY,
        ACTIVE_LOGIC_CORRECT_ANSWERS_KEY,
        ACTIVE_LOGIC_LESSON_OVER_KEY
    )
    keys.forEach { savedStateHandle.remove<Any>(it) }
}


// All variables that require their state to be saved in this screen

var CardViewModel.activeLessonLogicCardList: MutableState<List<Int>>
    get() {
        val state = savedStateHandle.get<MutableState<List<Int>>>(ACTIVE_LOGIC_CARD_LIST_KEY)
        return state ?: mutableStateOf<List<Int>>(emptyList()).also {
            savedStateHandle[ACTIVE_LOGIC_CARD_LIST_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[ACTIVE_LOGIC_CARD_LIST_KEY] = value
    }

var CardViewModel.activeLessonLogicTotalCards: MutableState<Int>
    get() {
        val state = savedStateHandle.get<MutableState<Int>>(ACTIVE_LOGIC_TOTAL_CARDS_KEY)
        return state ?: mutableIntStateOf(0).also {
            savedStateHandle[ACTIVE_LOGIC_TOTAL_CARDS_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[ACTIVE_LOGIC_TOTAL_CARDS_KEY] = value
    }

var CardViewModel.activeLessonLogicActive: MutableState<Boolean>
    get() {
        val state = savedStateHandle.get<MutableState<Boolean>>(ACTIVE_LOGIC_ACTIVE_KEY)
        return state ?: mutableStateOf(false).also {
            savedStateHandle[ACTIVE_LOGIC_ACTIVE_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[ACTIVE_LOGIC_ACTIVE_KEY] = value
    }

var CardViewModel.activeLessonLogicCurrentCardIndex: MutableState<Int>
    get() {
        val state = savedStateHandle.get<MutableState<Int>>(ACTIVE_LOGIC_CURRENT_CARD_INDEX_KEY)
        return state ?: mutableStateOf(0).also {
            savedStateHandle[ACTIVE_LOGIC_CURRENT_CARD_INDEX_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[ACTIVE_LOGIC_CURRENT_CARD_INDEX_KEY] = value
    }

var CardViewModel.activeLessonLogicCorrectAnswers: MutableState<Int>
    get() {
        val state = savedStateHandle.get<MutableState<Int>>(ACTIVE_LOGIC_CORRECT_ANSWERS_KEY)
        return state ?: mutableStateOf(0).also {
            savedStateHandle[ACTIVE_LOGIC_CORRECT_ANSWERS_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[ACTIVE_LOGIC_CORRECT_ANSWERS_KEY] = value
    }
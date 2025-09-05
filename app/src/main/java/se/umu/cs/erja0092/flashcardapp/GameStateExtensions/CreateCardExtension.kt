package se.umu.cs.erja0092.flashcardapp.GameStateExtensions

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import se.umu.cs.erja0092.flashcardapp.CardViewModel


// All keys relation to the CreateCard variables
private const val CREATE_CARD_QUESTION_KEY = "create_card_question"
private const val CREATE_CARD_ANSWER_KEY = "create_card_answer"


/**
 * Reset all the savedStateHandles.
 * (Forget last saved state from the CreateCard screen)
 */
fun CardViewModel.clearCreateCardState() {
    val keys = listOf(
        CREATE_CARD_QUESTION_KEY,
        CREATE_CARD_ANSWER_KEY
    ) // Add all keys you want to clear
    keys.forEach { savedStateHandle.remove<Any>(it) }
}


// All variables that require their state to be saved in this screen

var CardViewModel.createCardAnswer: MutableState<String>
    get() {
        val state = savedStateHandle.get<MutableState<String>>(CREATE_CARD_QUESTION_KEY)
        return state ?: mutableStateOf("").also {
            savedStateHandle[CREATE_CARD_QUESTION_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[CREATE_CARD_QUESTION_KEY] = value
    }

var CardViewModel.createCardQuestion: MutableState<String>
    get() {
        val state = savedStateHandle.get<MutableState<String>>(CREATE_CARD_ANSWER_KEY)
        return state ?: mutableStateOf("").also {
            savedStateHandle[CREATE_CARD_ANSWER_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[CREATE_CARD_ANSWER_KEY] = value
    }

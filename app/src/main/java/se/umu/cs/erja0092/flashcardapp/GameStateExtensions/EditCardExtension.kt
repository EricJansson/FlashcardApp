package se.umu.cs.erja0092.flashcardapp.GameStateExtensions

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import se.umu.cs.erja0092.flashcardapp.CardViewModel


// All keys relation to the EditCard variables
private const val QUESTION_KEY = "edit_card_question"
private const val ANSWER_KEY = "edit_card_answer"

/**
 * Reset all the savedStateHandles.
 * (Forget last saved state during the EditCard screen)
 */
fun CardViewModel.clearEditCardState() {
    val keys = listOf(
        QUESTION_KEY,
        ANSWER_KEY
    ) // Add all keys you want to clear
    keys.forEach { savedStateHandle.remove<Any>(it) }
}


// All variables that require their state to be saved in this screen

var CardViewModel.editCardQuestion: MutableState<String>
    get() {
        val state = savedStateHandle.get<MutableState<String>>(QUESTION_KEY)
        return state ?: mutableStateOf(invalidText).also {
            savedStateHandle[QUESTION_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[QUESTION_KEY] = value
    }

var CardViewModel.editCardAnswer: MutableState<String>
    get() {
        val state = savedStateHandle.get<MutableState<String>>(ANSWER_KEY)
        return state ?: mutableStateOf(invalidText).also {
            savedStateHandle[ANSWER_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[ANSWER_KEY] = value
    }

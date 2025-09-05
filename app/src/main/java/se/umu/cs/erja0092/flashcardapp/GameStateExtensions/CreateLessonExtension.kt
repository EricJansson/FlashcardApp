package se.umu.cs.erja0092.flashcardapp.GameStateExtensions

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import se.umu.cs.erja0092.flashcardapp.CardViewModel

// All keys relation to the CreateLesson variables
private const val CREATE_LESSON_TITLE_KEY = "create_lesson_title"
private const val CREATE_LESSON_DESC_KEY = "create_lesson_desc"


/**
 * Reset all the savedStateHandles.
 * (Forget last saved state from the CreateLesson screen)
 */
fun CardViewModel.clearCreateLessonState() {
    val keys = listOf(
        CREATE_LESSON_TITLE_KEY,
        CREATE_LESSON_DESC_KEY
    ) // Add all keys you want to clear
    keys.forEach { savedStateHandle.remove<Any>(it) }
}


// All variables that require their state to be saved in this screen

var CardViewModel.createLessonTitle: MutableState<String>
    get() {
        val state = savedStateHandle.get<MutableState<String>>(CREATE_LESSON_TITLE_KEY)
        return state ?: mutableStateOf(invalidText).also {
            savedStateHandle[CREATE_LESSON_TITLE_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[CREATE_LESSON_TITLE_KEY] = value
    }

var CardViewModel.createLessonDesc: MutableState<String>
    get() {
        val state = savedStateHandle.get<MutableState<String>>(CREATE_LESSON_DESC_KEY)
        return state ?: mutableStateOf(invalidText).also {
            savedStateHandle[CREATE_LESSON_DESC_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[CREATE_LESSON_DESC_KEY] = value
    }

package se.umu.cs.erja0092.flashcardapp.GameStateExtensions

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import se.umu.cs.erja0092.flashcardapp.CardViewModel
import android.util.Log


// All keys relation to the StartLesson variables
private const val START_LESSON_SELECTING_LESSON_KEY = "start_lesson_selecting"
private const val START_LESSON_TITLE_KEY = "start_lesson_title"
private const val START_LESSON_DESC_KEY = "start_lesson_desc"
private const val START_LESSON_REPEAT_KEY = "start_lesson_repeat"
private const val START_LESSON_SWAP_KEY = "start_lesson_swap"
private const val START_LESSON_RANDOMIZE_KEY = "start_lesson_randomize"


/**
 * Reset all the savedStateHandles.
 * (Forget last saved state from the StartLesson screen)
 */
fun CardViewModel.clearStartLessonState() {
    this.viewModelLessonRepeats.value = 1
    this.viewModelSwapAnswer.value = false
    this.viewModelRandomizeLesson.value = false

    this.lessonRepeats = 1
    this.swapAnswer = false
    this.randomizeLesson = false

    val keys = listOf(
        START_LESSON_SELECTING_LESSON_KEY,
        START_LESSON_TITLE_KEY,
        START_LESSON_DESC_KEY,
        START_LESSON_REPEAT_KEY,
        START_LESSON_SWAP_KEY,
        START_LESSON_RANDOMIZE_KEY
    ) // Add all keys you want to clear
    keys.forEach { savedStateHandle.remove<Any>(it) }
    Log.e("debug", "~ Reset startLesson saveHandles ~")

    // TechnicalDept++
    clearStartLessonOptionsSavedState()
}


// All variables that require their state to be saved in this screen

var CardViewModel.startLessonSelectingLesson: MutableState<Boolean>
    get() {
        val state = savedStateHandle.get<MutableState<Boolean>>(START_LESSON_SELECTING_LESSON_KEY)
        return state ?: mutableStateOf(true).also {
            savedStateHandle[START_LESSON_SELECTING_LESSON_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[START_LESSON_SELECTING_LESSON_KEY] = value
    }

var CardViewModel.startLessonTitle: MutableState<String>
    get() {
        val state = savedStateHandle.get<MutableState<String>>(START_LESSON_TITLE_KEY)
        return state ?: mutableStateOf("").also {
            savedStateHandle[START_LESSON_TITLE_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[START_LESSON_TITLE_KEY] = value
    }

var CardViewModel.startLessonDesc: MutableState<String>
    get() {
        val state = savedStateHandle.get<MutableState<String>>(START_LESSON_DESC_KEY)
        return state ?: mutableStateOf("").also {
            savedStateHandle[START_LESSON_DESC_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[START_LESSON_DESC_KEY] = value
    }
/*
var CardViewModel.startLessonRepeat: MutableState<Int>
    get() {
        val state = savedStateHandle.get<MutableState<Int>>(START_LESSON_REPEAT_KEY)
        return state ?: mutableStateOf(1).also {
            savedStateHandle[START_LESSON_REPEAT_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[START_LESSON_REPEAT_KEY] = value
    }

var CardViewModel.startLessonSwap: MutableState<Boolean>
    get() {
        val state = savedStateHandle.get<MutableState<Boolean>>(START_LESSON_SWAP_KEY)
        return state ?: mutableStateOf(false).also {
            savedStateHandle[START_LESSON_SWAP_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[START_LESSON_SWAP_KEY] = value
    }

var CardViewModel.startLessonRandomize: MutableState<Boolean>
    get() {
        val state = savedStateHandle.get<MutableState<Boolean>>(START_LESSON_RANDOMIZE_KEY)
        return state ?: mutableStateOf(false).also {
            savedStateHandle[START_LESSON_RANDOMIZE_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[START_LESSON_RANDOMIZE_KEY] = value
    }
*/
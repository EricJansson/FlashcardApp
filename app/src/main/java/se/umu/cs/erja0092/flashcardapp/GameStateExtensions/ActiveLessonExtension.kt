package se.umu.cs.erja0092.flashcardapp.GameStateExtensions

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import se.umu.cs.erja0092.flashcardapp.CardViewModel

// All keys relation to the activeLesson variables
private const val ACTIVE_LESSON_SHOW_CORRECT_WRONG_BUTTONS_KEY = "show_correct_wrong_buttons"
private const val ACTIVE_LESSON_IN_ACTIVE_LESSON_KEY = "in_active_lesson"
private const val ACTIVE_LESSON_GAME_STATE_KEY = "game_state"
private const val ACTIVE_LESSON_SHOW_QUESTION_KEY = "show_question"
private const val ACTIVE_LESSON_LESSON_OVER_KEY = "lesson_over"
private const val ACTIVE_LESSON_SHOW_DIALOG_KEY = "show_dialog"
private const val ACTIVE_LESSON_LESSON_STARTED_KEY = "lesson_started"
private const val ACTIVE_LESSON_LESSON_EMPTY_KEY = "lesson_empty"
private const val ACTIVE_LESSON_START_TIME_KEY = "start_time"
private const val ACTIVE_LESSON_END_TIME_KEY = "end_time"


/**
 * Reset all the savedStateHandles.
 * (Forget last saved state from the ActiveLesson screen)
 */
fun CardViewModel.clearActiveLessonState() {
    val keys = listOf(
        ACTIVE_LESSON_SHOW_CORRECT_WRONG_BUTTONS_KEY,
        ACTIVE_LESSON_IN_ACTIVE_LESSON_KEY,
        ACTIVE_LESSON_GAME_STATE_KEY,
        ACTIVE_LESSON_SHOW_QUESTION_KEY,
        ACTIVE_LESSON_LESSON_OVER_KEY,
        ACTIVE_LESSON_SHOW_DIALOG_KEY,
        ACTIVE_LESSON_LESSON_STARTED_KEY,
        ACTIVE_LESSON_LESSON_EMPTY_KEY,
        ACTIVE_LESSON_START_TIME_KEY,
        ACTIVE_LESSON_END_TIME_KEY
    ) // Add all keys you want to clear
    keys.forEach { savedStateHandle.remove<Any>(it) }

    // Remove ActiveLessonLogic here too
    this.clearActiveLessonLogicState()
}


// All variables that require their state to be saved in this screen

var CardViewModel.showQuestion: MutableState<Boolean>
    get() {
        val state = savedStateHandle.get<MutableState<Boolean>>(ACTIVE_LESSON_SHOW_QUESTION_KEY)
        return state ?: mutableStateOf(false).also {
            savedStateHandle[ACTIVE_LESSON_SHOW_QUESTION_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[ACTIVE_LESSON_SHOW_QUESTION_KEY] = value
    }

var CardViewModel.showCorrectWrongButtons: MutableState<Boolean>
    get() {
        val state = savedStateHandle.get<MutableState<Boolean>>(ACTIVE_LESSON_SHOW_CORRECT_WRONG_BUTTONS_KEY)
        return state ?: mutableStateOf(false).also {
            savedStateHandle[ACTIVE_LESSON_SHOW_CORRECT_WRONG_BUTTONS_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[ACTIVE_LESSON_SHOW_CORRECT_WRONG_BUTTONS_KEY] = value
    }

var CardViewModel.inActiveLesson: MutableState<Boolean>
    get() {
        val state = savedStateHandle.get<MutableState<Boolean>>(ACTIVE_LESSON_IN_ACTIVE_LESSON_KEY)
        return state ?: mutableStateOf(false).also {
            savedStateHandle[ACTIVE_LESSON_IN_ACTIVE_LESSON_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[ACTIVE_LESSON_IN_ACTIVE_LESSON_KEY] = value
    }

var CardViewModel.lessonOver: MutableState<Boolean>
    get() {
        val state = savedStateHandle.get<MutableState<Boolean>>(ACTIVE_LESSON_LESSON_OVER_KEY)
        return state ?: mutableStateOf(false).also {
            savedStateHandle[ACTIVE_LESSON_LESSON_OVER_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[ACTIVE_LESSON_LESSON_OVER_KEY] = value
    }

var CardViewModel.showDialog: MutableState<Boolean>
    get() {
        val state = savedStateHandle.get<MutableState<Boolean>>(ACTIVE_LESSON_SHOW_DIALOG_KEY)
        return state ?: mutableStateOf(false).also {
            savedStateHandle[ACTIVE_LESSON_SHOW_DIALOG_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[ACTIVE_LESSON_SHOW_DIALOG_KEY] = value
    }

var CardViewModel.lessonStarted: MutableState<Boolean>
    get() {
        val state = savedStateHandle.get<MutableState<Boolean>>(ACTIVE_LESSON_LESSON_STARTED_KEY)
        return state ?: mutableStateOf(false).also {
            savedStateHandle[ACTIVE_LESSON_LESSON_STARTED_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[ACTIVE_LESSON_LESSON_STARTED_KEY] = value
    }

var CardViewModel.lessonEmpty: MutableState<Boolean>
    get() {
        val state = savedStateHandle.get<MutableState<Boolean>>(ACTIVE_LESSON_LESSON_EMPTY_KEY)
        return state ?: mutableStateOf(false).also {
            savedStateHandle[ACTIVE_LESSON_LESSON_EMPTY_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[ACTIVE_LESSON_LESSON_EMPTY_KEY] = value
    }

var CardViewModel.startTime: MutableState<Long>
    get() {
        val state = savedStateHandle.get<MutableState<Long>>(ACTIVE_LESSON_START_TIME_KEY)
        return state ?: mutableLongStateOf(0L).also {
            savedStateHandle[ACTIVE_LESSON_START_TIME_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[ACTIVE_LESSON_START_TIME_KEY] = value
    }

var CardViewModel.endTime: MutableState<Long>
    get() {
        val state = savedStateHandle.get<MutableState<Long>>(ACTIVE_LESSON_END_TIME_KEY)
        return state ?: mutableLongStateOf(0L).also {
            savedStateHandle[ACTIVE_LESSON_END_TIME_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[ACTIVE_LESSON_END_TIME_KEY] = value
    }

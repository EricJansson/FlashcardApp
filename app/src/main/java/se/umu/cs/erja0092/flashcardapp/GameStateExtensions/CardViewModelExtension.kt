package se.umu.cs.erja0092.flashcardapp.GameStateExtensions

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import se.umu.cs.erja0092.flashcardapp.CardViewModel
import android.util.Log


// Keys for the variables to be saved in the stateHandle
private const val VIEW_MODEL_EDITING_DATA_KEY = "view_model_editing_data"
private const val VIEW_MODEL_ACTIVE_LESSON_ID_KEY = "view_model_active_lesson_id"
private const val VIEW_MODEL_ACTIVE_CARD_ID_KEY = "view_model_active_card_id"
private const val VIEW_MODEL_LESSON_REPEATS_KEY = "view_model_lesson_repeats"
private const val VIEW_MODEL_RANDOMIZE_LESSON_KEY = "view_model_randomize_lesson"
private const val VIEW_MODEL_SWAP_ANSWER_KEY = "view_model_swap_answer"
private const val VIEW_MODEL_MOTION_SENSOR_ON_KEY = "view_model_motion_sensor_on"
private const val VIEW_MODEL_TITLE_KEY = "view_model_title"
private const val VIEW_MODEL_DESCRIPTION_KEY = "view_model_description"
private const val VIEW_MODEL_CARD_AMOUNT_KEY = "view_model_card_amount"
private const val VIEW_MODEL_CORRECT_AMOUNT_KEY = "view_model_correct_amount"
private const val VIEW_MODEL_DURATION_KEY = "view_model_duration"


// Function to clear all the saved state handles
fun CardViewModel.clearViewModelSavedState() {
    val keys = listOf(
        VIEW_MODEL_EDITING_DATA_KEY,
        VIEW_MODEL_ACTIVE_LESSON_ID_KEY,
        VIEW_MODEL_ACTIVE_CARD_ID_KEY,
        VIEW_MODEL_LESSON_REPEATS_KEY,
        VIEW_MODEL_RANDOMIZE_LESSON_KEY,
        VIEW_MODEL_SWAP_ANSWER_KEY,
        VIEW_MODEL_MOTION_SENSOR_ON_KEY,
        VIEW_MODEL_TITLE_KEY,
        VIEW_MODEL_DESCRIPTION_KEY,
        VIEW_MODEL_CARD_AMOUNT_KEY,
        VIEW_MODEL_CORRECT_AMOUNT_KEY,
        VIEW_MODEL_DURATION_KEY
    )
    keys.forEach { savedStateHandle.remove<Any>(it) }
}

// Function to clear all the saved state handles
fun CardViewModel.clearStartLessonOptionsSavedState() {
    val keys = listOf(
        VIEW_MODEL_LESSON_REPEATS_KEY,
        VIEW_MODEL_RANDOMIZE_LESSON_KEY,
        VIEW_MODEL_SWAP_ANSWER_KEY
    )
    keys.forEach { savedStateHandle.remove<Any>(it) }
}


// Variables with their state being saved in the stateHandle
var CardViewModel.viewModelEditingData: MutableState<Boolean>
    get() {
        val state = savedStateHandle.get<MutableState<Boolean>>(VIEW_MODEL_EDITING_DATA_KEY)
        return state ?: mutableStateOf(false).also {
            savedStateHandle[VIEW_MODEL_EDITING_DATA_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[VIEW_MODEL_EDITING_DATA_KEY] = value
    }

var CardViewModel.viewModelActiveLessonId: MutableState<Int>
    get() {
        val state = savedStateHandle.get<MutableState<Int>>(VIEW_MODEL_ACTIVE_LESSON_ID_KEY)
        return state ?: mutableIntStateOf(0).also {
            savedStateHandle[VIEW_MODEL_ACTIVE_LESSON_ID_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[VIEW_MODEL_ACTIVE_LESSON_ID_KEY] = value
    }

var CardViewModel.viewModelActiveCardId: MutableState<Int>
    get() {
        val state = savedStateHandle.get<MutableState<Int>>(VIEW_MODEL_ACTIVE_CARD_ID_KEY)
        return state ?: mutableIntStateOf(0).also {
            savedStateHandle[VIEW_MODEL_ACTIVE_CARD_ID_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[VIEW_MODEL_ACTIVE_CARD_ID_KEY] = value
    }

var CardViewModel.viewModelLessonRepeats: MutableState<Int>
    get() {
        val state = savedStateHandle.get<MutableState<Int>>(VIEW_MODEL_LESSON_REPEATS_KEY)
        return state ?: mutableIntStateOf(1).also {
            savedStateHandle[VIEW_MODEL_LESSON_REPEATS_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[VIEW_MODEL_LESSON_REPEATS_KEY] = value
    }

var CardViewModel.viewModelRandomizeLesson: MutableState<Boolean>
    get() {
        val state = savedStateHandle.get<MutableState<Boolean>>(VIEW_MODEL_RANDOMIZE_LESSON_KEY)
        return state ?: mutableStateOf(false).also {
            savedStateHandle[VIEW_MODEL_RANDOMIZE_LESSON_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[VIEW_MODEL_RANDOMIZE_LESSON_KEY] = value
    }

var CardViewModel.viewModelSwapAnswer: MutableState<Boolean>
    get() {
        val state = savedStateHandle.get<MutableState<Boolean>>(VIEW_MODEL_SWAP_ANSWER_KEY)
        return state ?: mutableStateOf(false).also {
            savedStateHandle[VIEW_MODEL_SWAP_ANSWER_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[VIEW_MODEL_SWAP_ANSWER_KEY] = value
    }

var CardViewModel.viewModelMotionSensorOn: MutableState<Boolean>
    get() {
        val state = savedStateHandle.get<MutableState<Boolean>>(VIEW_MODEL_MOTION_SENSOR_ON_KEY)
        return state ?: mutableStateOf(false).also {
            savedStateHandle[VIEW_MODEL_MOTION_SENSOR_ON_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[VIEW_MODEL_MOTION_SENSOR_ON_KEY] = value
    }

var CardViewModel.viewModelTitle: MutableState<String>
    get() {
        val state = savedStateHandle.get<MutableState<String>>(VIEW_MODEL_TITLE_KEY)
        return state ?: mutableStateOf("").also {
            savedStateHandle[VIEW_MODEL_TITLE_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[VIEW_MODEL_TITLE_KEY] = value
    }

var CardViewModel.viewModelDescription: MutableState<String>
    get() {
        val state = savedStateHandle.get<MutableState<String>>(VIEW_MODEL_DESCRIPTION_KEY)
        return state ?: mutableStateOf("").also {
            savedStateHandle[VIEW_MODEL_DESCRIPTION_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[VIEW_MODEL_DESCRIPTION_KEY] = value
    }

var CardViewModel.viewModelCardAmount: MutableState<Int>
    get() {
        val state = savedStateHandle.get<MutableState<Int>>(VIEW_MODEL_CARD_AMOUNT_KEY)
        return state ?: mutableIntStateOf(0).also {
            savedStateHandle[VIEW_MODEL_CARD_AMOUNT_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[VIEW_MODEL_CARD_AMOUNT_KEY] = value
    }

var CardViewModel.viewModelCorrectAmount: MutableState<Int>
    get() {
        val state = savedStateHandle.get<MutableState<Int>>(VIEW_MODEL_CORRECT_AMOUNT_KEY)
        return state ?: mutableIntStateOf(0).also {
            savedStateHandle[VIEW_MODEL_CORRECT_AMOUNT_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[VIEW_MODEL_CORRECT_AMOUNT_KEY] = value
    }

var CardViewModel.viewModelDuration: MutableState<Long>
    get() {
        val state = savedStateHandle.get<MutableState<Long>>(VIEW_MODEL_DURATION_KEY)
        return state ?: mutableLongStateOf(0).also {
            savedStateHandle[VIEW_MODEL_DURATION_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[VIEW_MODEL_DURATION_KEY] = value
    }
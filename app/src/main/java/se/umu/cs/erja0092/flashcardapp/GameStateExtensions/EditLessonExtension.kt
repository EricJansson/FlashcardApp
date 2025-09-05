package se.umu.cs.erja0092.flashcardapp.GameStateExtensions

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import se.umu.cs.erja0092.flashcardapp.CardViewModel


// All keys relation to the EditLesson variables
private const val TITLE_KEY = "title"
private const val DESC_KEY = "desc"
private const val IS_EDITING_TITLE_KEY = "is_editing_title"
private const val IS_EDITING_DESC_KEY = "is_editing_desc"


/**
 * Reset all the savedStateHandles.
 * (Forget last saved state from the EditLesson screen)
 */
fun CardViewModel.clearEditLessonState() {
    val keys = listOf(
        TITLE_KEY,
        DESC_KEY,
        IS_EDITING_TITLE_KEY,
        IS_EDITING_DESC_KEY
    ) // Add all keys you want to clear
    keys.forEach { savedStateHandle.remove<Any>(it) }
}


// All variables that require their state to be saved in this screen

var CardViewModel.editLessonTitle: MutableState<String>
    get() {
        val state = savedStateHandle.get<MutableState<String>>(TITLE_KEY)
        return state ?: mutableStateOf("").also {
            savedStateHandle[TITLE_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[TITLE_KEY] = value
    }

var CardViewModel.editLessonDesc: MutableState<String>
    get() {
        val state = savedStateHandle.get<MutableState<String>>(DESC_KEY)
        return state ?: mutableStateOf("").also {
            savedStateHandle[DESC_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[DESC_KEY] = value
    }

var CardViewModel.isEditingTitle: MutableState<Boolean>
    get() {
        val state = savedStateHandle.get<MutableState<Boolean>>(IS_EDITING_TITLE_KEY)
        return state ?: mutableStateOf(false).also {
            savedStateHandle[IS_EDITING_TITLE_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[IS_EDITING_TITLE_KEY] = value
    }

var CardViewModel.isEditingDesc: MutableState<Boolean>
    get() {
        val state = savedStateHandle.get<MutableState<Boolean>>(IS_EDITING_DESC_KEY)
        return state ?: mutableStateOf(false).also {
            savedStateHandle[IS_EDITING_DESC_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[IS_EDITING_DESC_KEY] = value
    }

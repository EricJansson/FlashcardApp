package se.umu.cs.erja0092.flashcardapp.GameStateExtensions

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import se.umu.cs.erja0092.flashcardapp.CardViewModel


// All keys relation to the settings variables
private const val MOTION_SENSOR_STATUS_KEY = "motion_sensor_status"


// All variables that require their state to be saved in this screen

var CardViewModel.motionSensorStatus: MutableState<Boolean>
    get() {
        val state = savedStateHandle.get<MutableState<Boolean>>(MOTION_SENSOR_STATUS_KEY)
        return state ?: mutableStateOf(false).also {
            savedStateHandle[MOTION_SENSOR_STATUS_KEY] = it
        }
    }
    set(value) {
        savedStateHandle[MOTION_SENSOR_STATUS_KEY] = value
    }
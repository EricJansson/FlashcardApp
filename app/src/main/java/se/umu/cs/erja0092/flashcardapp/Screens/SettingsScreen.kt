package se.umu.cs.erja0092.flashcardapp.Screens

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import se.umu.cs.erja0092.flashcardapp.CardViewModel
import se.umu.cs.erja0092.flashcardapp.MotionSensorController
import se.umu.cs.erja0092.flashcardapp.ScreenFunctions

class SettingsScreen {

    /**
     * Displays a screen that is navigable to from anywhere in the app.
     * Lets the user to enable/disable the use of the motion sensor during an active lesson.
     */
    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    @Composable
    fun Settings(navController: NavController, cardViewModel: CardViewModel) {
        var motionSensorOn by remember { cardViewModel::motionSensorOn }
        Scaffold (
            topBar = {
                ScreenFunctions().CustomTopBar("Settings", navController, cardViewModel)
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.align(Alignment.Center)) {
                    Row(
                        modifier = Modifier
                            .wrapContentWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Settings option
                        Text(
                            text = "Motion sensors ON",
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        // Enable or disable the motion sensor for the Active lesson screen
                        Checkbox(
                            checked = motionSensorOn,
                            onCheckedChange = {
                                motionSensorOn = !motionSensorOn
                                cardViewModel.motionSensorOn = motionSensorOn
                                if (!motionSensorOn) {
                                    MotionSensorController.stopMotionSensing()
                                    Log.i("debug", "Motion sensor OFF")
                                }
                            },
                            colors = CheckboxDefaults.colors(
                                checkedColor = MaterialTheme.colorScheme.onSurface,
                                uncheckedColor = MaterialTheme.colorScheme.onSurface,
                                checkmarkColor = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }
            }
        }
    }
}
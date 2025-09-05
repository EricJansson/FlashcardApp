package se.umu.cs.erja0092.flashcardapp.Screens

import android.annotation.SuppressLint
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import se.umu.cs.erja0092.flashcardapp.CardViewModel
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.clearStartLessonState
import se.umu.cs.erja0092.flashcardapp.ScreenFunctions
import se.umu.cs.erja0092.flashcardapp.ui.theme.FlashcardAppTheme
import kotlin.math.round

class Results {

    /**
     * Displays the results from the previous active lesson. Displays the score and time it took
     * to complete the lesson. Shows 2 buttons
     */
    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter", "DefaultLocale")
    @Composable
    fun ResultsScreen(navController: NavController, cardViewModel: CardViewModel) {
        BackHandler {
            // Reset all Start_new_lesson option values
            cardViewModel.clearStartLessonState()
            // Makes sure the composable will update correctly in the next screen
            cardViewModel.activeLessonId = -1
            navController.popBackStack()
            navController.popBackStack()
        }
        Scaffold (
            topBar = {
                ScreenFunctions().CustomTopBar("Results", navController, cardViewModel)
            }
        ) {innerPadding ->
            Box (modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                ) {
                    // Display the title of the completed lesson
                    Text(
                        text = cardViewModel.title,
                        fontSize = 24.sp,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(start = 16.dp, end = 16.dp),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(44.dp))
                    // Calculating and formatting the score percentage
                    var percentScore = ""
                    if (cardViewModel.correctAmount > 0) { // Handle division by 0
                        var decimalNum = cardViewModel.correctAmount.toDouble() / cardViewModel.cardAmount.toDouble()
                        percentScore = "(${round((decimalNum * 100))}%)"
                    }
                    val formattedScore = "Score: ${cardViewModel.correctAmount}/${cardViewModel.cardAmount} " + percentScore
                    // Display formattedScore
                    Text(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally),
                        text = formattedScore
                    )
                    // Format the time correctly
                    val minutes = cardViewModel.duration / 1000 / 60
                    val seconds = (cardViewModel.duration / 1000) % 60
                    val time = String.format("%02d:%02d", minutes, seconds)
                    // Display the time
                    Text(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally),
                        text = "Time: $time")
                    Spacer(modifier = Modifier.height(8.dp))
                    // Select new lesson button. Navigates back to Start new lesson
                    Button(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally),
                        onClick = {
                            // Reset all Start_new_lesson option values
                            cardViewModel.activeLessonId = -1
                            cardViewModel.clearStartLessonState()
                            navController.popBackStack("start_lesson", inclusive = false)
                        }
                    ) { Text(text = "Select new lesson") }
                    // Return to Home button. Navigates back to Start screen
                    Button(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally),
                        onClick = {
                            cardViewModel.activeLessonId = -1
                            navController.popBackStack("home", inclusive = false)
                        }
                    ) { Text(text = "Return to Home") }
                }
            }
        }
    }
}
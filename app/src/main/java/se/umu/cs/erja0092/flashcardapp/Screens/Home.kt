package se.umu.cs.erja0092.flashcardapp.Screens

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import se.umu.cs.erja0092.flashcardapp.CardViewModel
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.clearStartLessonState
import se.umu.cs.erja0092.flashcardapp.R
import se.umu.cs.erja0092.flashcardapp.ScreenFunctions
import se.umu.cs.erja0092.flashcardapp.ui.theme.FlashcardAppTheme

class Home {

    /**
     * Display the homescreen of the app. Shows an image on the startscreen that adapts to the screen size (i.e. landscape).
     * Shows 2 buttons that direct to Start lesson and Lesson list. The back arrow in the topAppBar is removed and using the back arrow will close the app.
     */
    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    @Composable
    fun HomeScreen(navController: NavController, cardViewModel: CardViewModel, modifier: Modifier = Modifier) {
        Scaffold (
            topBar = {
                ScreenFunctions().CustomTopBar("Flashcard app", navController, cardViewModel)
            }
        ) {innerPadding ->
            Box (modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    // Flashcard icon
                    Image(
                        painter = painterResource(id = R.drawable.flashcard_icon),
                        contentDescription = "homepage_image",
                        contentScale = ContentScale.Fit, // Scale the image to fill the container and crop any overflow
                        modifier = Modifier
                            .fillMaxSize()
                            .align(Alignment.CenterHorizontally)
                            .weight(1f)
                    )
                    // Navigate to Start new lesson
                    Button(
                        onClick = {
                            // Reset all Start_new_lesson option values
                            cardViewModel.clearStartLessonState()
                            // Makes sure the composable will update correctly in the next screen
                            cardViewModel.activeLessonId = -1
                            navController.navigate("start_lesson")
                        },
                        modifier = modifier
                            .align(Alignment.CenterHorizontally),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text(text = "Start lesson")
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    // Navigate to Lesson list
                    Button(
                        onClick = { navController.navigate("list_of_lessons") },
                        modifier = modifier
                            .align(Alignment.CenterHorizontally),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text(text = "Lesson list")
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}
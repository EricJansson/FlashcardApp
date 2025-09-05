package se.umu.cs.erja0092.flashcardapp

import android.annotation.SuppressLint
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.SavedStateViewModelFactory
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.clearEditLessonState
import se.umu.cs.erja0092.flashcardapp.Screens.ActiveLesson
import se.umu.cs.erja0092.flashcardapp.Screens.CreateCard
import se.umu.cs.erja0092.flashcardapp.Screens.CreateLesson
import se.umu.cs.erja0092.flashcardapp.Screens.EditCard
import se.umu.cs.erja0092.flashcardapp.Screens.EditLesson
import se.umu.cs.erja0092.flashcardapp.Screens.Home
import se.umu.cs.erja0092.flashcardapp.Screens.ListOfLessons
import se.umu.cs.erja0092.flashcardapp.Screens.Results
import se.umu.cs.erja0092.flashcardapp.Screens.SettingsScreen
import se.umu.cs.erja0092.flashcardapp.Screens.StartLesson
import se.umu.cs.erja0092.flashcardapp.ui.theme.FlashcardAppTheme


class MainActivity : ComponentActivity() {
    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Initializes the CardViewModel that's used in the app
        val cardViewModel: CardViewModel by viewModels {
            SavedStateViewModelFactory(application, this)
        }
        enableEdgeToEdge()

        // First time running the app
        initializeApp(this, cardViewModel)

        setContent {
            FlashcardAppTheme {
                val navController = rememberNavController()
                Scaffold(modifier = Modifier.fillMaxSize()) {
                    // The complete list of navigable screens in the app
                    NavHost(navController = navController, startDestination = "home") {
                        // Home Screen
                        composable("home") {
                            Home().HomeScreen(navController, cardViewModel)
                        }

                        // Settings
                        composable("settings") {
                            SettingsScreen().Settings(navController, cardViewModel)
                        }

                        // Start Lesson Screen
                        composable("start_lesson") {
                            StartLesson().StartLessonScreen(navController, cardViewModel)
                        }

                        // Active Lesson Screen
                        composable("active_lesson") {
                            ActiveLesson(cardViewModel).ActiveLessonWithMotionSensing(navController)
                        }

                        // Results Screen
                        composable("results") {
                            Results().ResultsScreen(navController, cardViewModel)
                        }

                        // List of Lessons Screen
                        composable("list_of_lessons") {
                            ListOfLessons().ListOfLessonsScreen(navController, cardViewModel)
                        }

                        // Create Lesson Screen
                        composable("create_lesson") {
                            CreateLesson().CreateLessonScreen(navController, cardViewModel)
                        }

                        // Edit Lesson Screen
                        composable("edit_lesson") {
                            EditLesson().EditLessonScreen(navController, cardViewModel)
                        }

                        // Edit Card Screen
                        composable("edit_card") {
                            EditCard().EditCardScreen(navController, cardViewModel)
                        }

                        // Create Card Screen
                        composable("create_card") {
                            CreateCard().CreateCardScreen(navController, cardViewModel)
                        }
                    }
                }
            }
        }
    }

    /**
     * Pausing activity should stop motion sensor from draining batteries
     */
    override fun onPause() {
        super.onPause()
        MotionSensorController.stopMotionSensing()
    }

    /**
     * This will check if it's the first time the app has been started. There it will initialize the database
     * with the premade lessons created for this app.
     */
    private fun initializeApp(context: Context, cardViewModel: CardViewModel) {
        val sharedPreferences = context.getSharedPreferences("AppPreferences", Context.MODE_PRIVATE)
        val isFirstTime = sharedPreferences.getBoolean("isFirstTime", true)
        if (isFirstTime) {
            cardViewModel.initializeDatabase()
            //      Removes all items in the database (Try multiple times if needed)
            // context.deleteDatabase("CardData_DB")
            // Set the flag to false so this block doesn't run again
            sharedPreferences.edit().putBoolean("isFirstTime", false).apply()
        }
    }

}




package se.umu.cs.erja0092.flashcardapp.Screens

import android.annotation.SuppressLint
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import se.umu.cs.erja0092.flashcardapp.CardViewModel
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.createCardAnswer
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.createCardQuestion
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.createLessonDesc
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.createLessonTitle
import se.umu.cs.erja0092.flashcardapp.LessonData
import se.umu.cs.erja0092.flashcardapp.ScreenFunctions
import se.umu.cs.erja0092.flashcardapp.ui.theme.FlashcardAppTheme

class CreateLesson {

    val MAX_TITLE_LENGTH = 40
    val MAX_DESC_LENGTH = 100
    private lateinit var tempLesson: LessonData

    /**
     * Displays the main screen that includes the form from LessonItem()
     * Handles the back button to make sure the user wants to discard any changes.
     */
    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    @Composable
    fun CreateLessonScreen(navController: NavController, cardViewModel: CardViewModel) {
        var showDialog by remember { mutableStateOf(false) }
        var titleText by remember { cardViewModel::createLessonTitle }
        var descText by remember { cardViewModel::createLessonDesc }
        var editingData by remember { mutableStateOf(true) }
        val scrollState = rememberScrollState()
        tempLesson = LessonData("", "", 0, 0, 0)

        if (titleText.value == cardViewModel.invalidText) {
            titleText.value = ""
        }
        if (descText.value == cardViewModel.invalidText) {
            descText.value = ""
        }
        tempLesson = tempLesson.copy(title = titleText.value)
        tempLesson = tempLesson.copy(description = descText.value)

        cardViewModel.editingData = editingData
        // Intercept the back button press
        BackHandler {
            showDialog = true
        }

        Scaffold (
            topBar = {
                ScreenFunctions().CustomTopBar("Create lesson", navController, cardViewModel )
            }
        ) {innerPadding ->
            Box (modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
            ) {
                Column (
                    modifier = Modifier
                        .align(Alignment.Center)
                        // Useful when in landscape mode to see the whole form
                        .verticalScroll(scrollState)
                ) {
                    Log.e("debug", "titleText.value: ${titleText.value}")
                    Log.e("debug", "descText.value: ${descText.value}")
                    // The form for creating a new lesson
                    LessonItem(
                        titleText = titleText.value,
                        descText = descText.value,
                        cardViewModel = cardViewModel,
                        navController = navController,
                        onCardChange = { title, desc ->
                            titleText.value = title
                            descText.value = desc
                            tempLesson = tempLesson.copy(title = title, description = desc)
                        }
                    )
                }
            }
        }

        // Show the confirmation dialog when showDialog is true
        if (showDialog) {
            ScreenFunctions().ConfirmExitDialog(
                "Discard changes?",
                onDismiss = { showDialog = false }, // Dismiss the dialog without going back,
                onConfirm = {
                    navController.popBackStack() // Go back if confirmed
                    showDialog = false
                    editingData = false
                }

            )
        }
    }

    /**
     * Creates a form to input the title and description for the new lesson.
     * Provides two buttons that either save or discard the inputted data in the form.
     * Handles some exceptions for the form input like maximum length and the use of new-lines.
    */
    @Composable
    fun LessonItem(
        titleText: String,
        descText: String,
        onCardChange: (String, String) -> Unit,
        cardViewModel: CardViewModel,
        navController: NavController
    ) {
        var title by remember { cardViewModel::createLessonTitle }
        var desc by remember { cardViewModel::createLessonDesc }

        // Used incase the saveStateHandler is empty
        if (title.value != cardViewModel.invalidText)
            title.value = titleText

        // Used incase the saveStateHandler is empty
        if (desc.value != cardViewModel.invalidText)
            desc.value = descText

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(16.dp)
            ) {
                Text(
                    modifier = Modifier.padding(top = 8.dp, bottom = 8.dp),
                    text = "New lesson",
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    text = "Title:",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                // The title textField
                TextField(
                    value = title.value,
                    onValueChange = { newText ->
                        if (newText.count { it == '\n' } >= 1) { // It was considered to allow 1 new-line
                            return@TextField
                        } else if (newText.length > MAX_TITLE_LENGTH) {
                            title.value = newText.take(MAX_TITLE_LENGTH)
                        } else if (newText.length < MAX_TITLE_LENGTH) {
                            title.value = newText
                        }
                        onCardChange(newText, desc.value)
                    },
                    textStyle = TextStyle(
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 4.dp)
                )
                Text(
                    text = "Description:",
                    modifier = Modifier.padding(top = 12.dp),
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                // The description textField
                TextField(
                    value = desc.value,
                    onValueChange = { newText ->
                        if (newText.count { it == '\n' } >= 1) { // It was considered to allow 1 new-line
                            return@TextField
                        } else if (newText.length > MAX_DESC_LENGTH) {
                            desc.value = newText.take(MAX_DESC_LENGTH)
                        } else if (newText.length < MAX_DESC_LENGTH) {
                            desc.value = newText
                        }
                        onCardChange(title.value, newText)
                    },
                    textStyle = TextStyle(
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 4.dp)
                )
                // Button to Save the lesson to the database
                Button(
                    modifier = Modifier.padding(top = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    onClick = {
                        cardViewModel.createLesson(
                            title = tempLesson.title,
                            description = tempLesson.description
                        )
                        navController.popBackStack()
                        cardViewModel.editingData = false
                    }) {
                    Text("Save lesson")
                }
            }
        }
    }

}
package se.umu.cs.erja0092.flashcardapp.Screens

import android.annotation.SuppressLint
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import se.umu.cs.erja0092.flashcardapp.CardData
import se.umu.cs.erja0092.flashcardapp.CardViewModel
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.createCardAnswer
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.createCardQuestion
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.editCardAnswer
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.editCardQuestion
import se.umu.cs.erja0092.flashcardapp.R
import se.umu.cs.erja0092.flashcardapp.ScreenFunctions
import se.umu.cs.erja0092.flashcardapp.ui.theme.FlashcardAppTheme


class CreateCard {

    private lateinit var currentCardData: CardData
    val MAX_QUESTION_LENGTH = 80
    val MAX_ANSWER_LENGTH = 80

    /**
     * Displays the main screen that includes the form from CardItem()
     * Handles the back button to make sure the user wants to discard any changes.
     */
    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    @Composable
    fun CreateCardScreen(navController: NavController, cardViewModel: CardViewModel) {
        var showDialog by remember { mutableStateOf(false) }
        currentCardData = CardData("", "", cardViewModel.activeLessonId)
        var questionText by remember { cardViewModel::createCardQuestion }
        var answerText by remember { cardViewModel::createCardAnswer }
        val scrollState = rememberScrollState()

        currentCardData.question = questionText.value
        currentCardData.answer = answerText.value

        // Intercept the back button press
        BackHandler {
            showDialog = true
        }

        Scaffold (
            topBar = {
                ScreenFunctions().CustomTopBar("Create flashcard", navController, cardViewModel)
            }
        ) {innerPadding ->
            Box (modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        // Useful when in landscape mode to see the whole form
                        .verticalScroll(scrollState)
                ) {
                    // The form for creating a new card
                    CardItem(
                        questionText = questionText.value,
                        answerText = answerText.value,
                        cardViewModel = cardViewModel,
                        navController = navController,
                        onCardChange = { question, answer ->
                            questionText.value = question
                            answerText.value = answer
                            currentCardData = currentCardData.copy(question = question, answer = answer)
                        }
                    )
                }
            }
        }

        // Show the confirmation dialog when trying to leave this screen
        if (showDialog) {
            ScreenFunctions().ConfirmExitDialog(
                "Discard changes?",
                onDismiss = { showDialog = false }, // Dismiss the dialog without going back
                onConfirm = {
                    showDialog = false
                    navController.popBackStack() // Go back if confirmed
                }
            )
        }
    }

    /**
     * Creates a form to input the question and answer for the new flashcard.
     * Provides two buttons that either save or discard the inputted data in the form.
     * Handles some exceptions for the form input like maximum length and the use of new-lines.
     */
    @Composable
    fun CardItem(
        questionText: String,
        answerText: String,
        onCardChange: (String, String) -> Unit,
        cardViewModel: CardViewModel,
        navController: NavController
    ) {
        var question by remember { cardViewModel::createCardQuestion }
        var answer by remember { cardViewModel::createCardAnswer }

        // Used incase the saveStateHandler is empty
        if (question.value == "")
            question.value = questionText

        // Used incase the saveStateHandler is empty
        if (answer.value == "")
            answer.value = answerText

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
                    text = "New flashcard",
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    text = "Question:",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                // The question textField
                TextField(
                    value = question.value,
                    onValueChange = { newText ->
                        if (newText.contains('\n')) {
                            return@TextField
                        } else if (newText.length > MAX_QUESTION_LENGTH) {
                            question.value = newText.take(MAX_QUESTION_LENGTH)
                        } else if (newText.length < MAX_QUESTION_LENGTH) {
                            question.value = newText
                        }
                        onCardChange(question.value, answer.value)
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
                    text = "Answer:",
                    modifier = Modifier.padding(top = 12.dp),
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onPrimary
                )

                // The answer textField
                TextField(
                    value = answer.value,
                    onValueChange = { newText ->
                        if (newText.contains('\n')) {
                            return@TextField
                        } else if (newText.length > MAX_ANSWER_LENGTH) {
                            answer.value = newText.take(MAX_ANSWER_LENGTH)
                        } else if (newText.length < MAX_ANSWER_LENGTH) {
                            answer.value = newText
                        }
                        onCardChange(question.value, answer.value)
                    },
                    textStyle = TextStyle(
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 4.dp)
                )

                // The buttons on the bottom of the form
                Row {
                    Button(
                        modifier = Modifier
                            .padding(top = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        onClick = {
                            // Save the input from the textfields into the database as a new card
                            cardViewModel.addCard(currentCardData.question, currentCardData.answer, currentCardData.lessonId)
                            navController.popBackStack() // Go back if confirmed
                        }) {
                        Text("Save & Add")
                    }
                    Button(
                        modifier = Modifier
                            .padding(top = 8.dp, start = 12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        onClick = {
                            // Go back without saving anything
                            navController.popBackStack()
                        }) {
                        Text("Discard")
                    }
                }
            }
        }
    }


}
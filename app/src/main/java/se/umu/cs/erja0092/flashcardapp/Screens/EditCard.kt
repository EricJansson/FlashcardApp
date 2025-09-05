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
import androidx.compose.material3.ButtonColors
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
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.clearEditLessonState
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.editCardAnswer
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.editCardQuestion
import se.umu.cs.erja0092.flashcardapp.R
import se.umu.cs.erja0092.flashcardapp.ScreenFunctions
import se.umu.cs.erja0092.flashcardapp.ui.theme.FlashcardAppTheme
import androidx.compose.runtime.LaunchedEffect

class EditCard {
    private lateinit var currentCardData: CardData
    val MAX_QUESTION_LENGTH = 80
    val MAX_ANSWER_LENGTH = 80

    /**
     * Displays the Edit Card screen where users can modify the question and answer of a flashcard.
     * Handles the back button press, shows a dialog for unsaved changes, and allows saving or discarding changes.
     */
    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    @Composable
    fun EditCardScreen(navController: NavController, cardViewModel: CardViewModel) {
        var showDialog by remember { mutableStateOf(false) }
        cardViewModel.currentCard = cardViewModel.cardDataDao.getCard(cardViewModel.activeCardId)
        val currentCard by cardViewModel.currentCard.observeAsState()
        val scrollState = rememberScrollState()
        var questionText by remember { cardViewModel::editCardQuestion }
        var answerText by remember { cardViewModel::editCardAnswer }
        currentCardData = CardData("", "", cardViewModel.activeLessonId)

        currentCardData.question = cardViewModel.editCardQuestion.value
        currentCardData.answer = cardViewModel.editCardAnswer.value

        // Check if saved states are empty, and if so, assign values from currentCard

        LaunchedEffect(currentCard) {
            currentCard?.let { card ->
                // If the savedStateHandle has the default value, change QUESTION text
                if (cardViewModel.editCardQuestion.value == cardViewModel.invalidText) {
                    questionText.value = card.question
                }
                // If the savedStateHandle has the default value, change ANSWER text
                if (cardViewModel.editCardAnswer.value == cardViewModel.invalidText) {
                    answerText.value = card.answer
                }
                currentCardData = card.copy(
                    question = questionText.value,
                    answer = answerText.value,
                    id = card.id
                )
            }
        }

        // Intercept the back button press
        BackHandler {
            showDialog = true
        }

        Scaffold (
            topBar = {
                ScreenFunctions().CustomTopBar("Edit flashcard", navController, cardViewModel)
            }
        ) { innerPadding ->
            Box (modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth()
                        .padding(20.dp)
                        // Useful if the screen is in landscape mode. Might not fit the buttons otherwise
                        .verticalScroll(scrollState)
                ) {
                    currentCard?.let { card ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = 20.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .wrapContentHeight()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.primary)
                                    .padding(20.dp)
                            ) {
                                CardItem(
                                    cardViewModel = cardViewModel,
                                    item = card,
                                    onCardChange = { updatedCard ->
                                        questionText.value = updatedCard.question
                                        answerText.value = updatedCard.answer
                                        currentCardData = updatedCard.copy(question = questionText.value, answer = answerText.value)
                                        Log.e("debug", "    CHANGE currentCardData - Q: ${currentCardData.question}, A: ${currentCardData.answer}")
                                    }
                                )

                                Row {
                                    // SAVE changes button
                                    Button(
                                        modifier = Modifier
                                            .padding(top = 8.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.surface,
                                            contentColor = MaterialTheme.colorScheme.onSurface
                                        ),
                                        onClick = {
                                            Log.e("debug", "    UPDATE -> currentCardData - Q: ${currentCardData.question}, A: ${currentCardData.answer}, id: ${currentCardData.id}")
                                            Log.e("debug", "    (Copy of)        CardData - Q: ${card.question}, A: ${card.answer}, id: ${card.id}")
                                            currentCardData = currentCardData.copy(id = card.id)
                                            cardViewModel.updateCard(currentCardData)
                                            navController.popBackStack() // Go back if confirmed
                                        }
                                    ) {
                                        Text("Save changes")
                                    }
                                    // DISCARD changes button
                                    Button(
                                        modifier = Modifier
                                            .padding(top = 8.dp, start = 12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.surface,
                                            contentColor = MaterialTheme.colorScheme.onSurface
                                        ),
                                        onClick = {
                                            navController.popBackStack()
                                        }
                                    ) {
                                        Text("Cancel")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Show the confirmation dialog when showDialog is true
        if (showDialog) {
            ScreenFunctions().ConfirmExitDialog(
                "Discard any changes?",
                onConfirm = {
                    showDialog = false
                    cardViewModel.clearEditLessonState()
                    navController.popBackStack() // Go back if confirmed
                },
                onDismiss = { showDialog = false } // Dismiss the dialog without going back
            )
        }
    }

    /**
     * Displays a card item with editable fields for the question and answer.
     * Manages text input, length restrictions, and updates the card data when changes are made.
     */
    @SuppressLint("SuspiciousIndentation")
    @Composable
    fun CardItem(cardViewModel: CardViewModel, item: CardData, onCardChange: (CardData) -> Unit) {
        var questionText by remember { cardViewModel::editCardQuestion }
        var answerText by remember { cardViewModel::editCardAnswer }

        // Used when saveStateHandle is empty
        if (questionText.value == cardViewModel.invalidText)
            questionText.value = item.question

        // Used when saveStateHandle is empty
        if (answerText.value == cardViewModel.invalidText)
            answerText.value = item.answer

        Text(
            text = "Question:",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onPrimary
        )
        // Question text field
        TextField(
            value = questionText.value,
            onValueChange = { newText ->
                if (newText.count { it == '\n' } >= 1) { // Considered to allow 1 newline
                    return@TextField
                } else if (newText.length > MAX_QUESTION_LENGTH) {
                    questionText.value = newText.take(MAX_QUESTION_LENGTH)
                } else if (newText.length < MAX_QUESTION_LENGTH) {
                    questionText.value = newText
                }
                onCardChange(item.copy(question = questionText.value, answer = answerText.value))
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
        // Answer text field
        TextField(
            value = answerText.value,
            onValueChange = { newText ->
                if (newText.count { it == '\n' } >= 1) { // Considered to allow 1 newline
                    return@TextField
                } else if (newText.length > MAX_ANSWER_LENGTH) {
                    answerText.value = newText.take(MAX_ANSWER_LENGTH)
                } else if (newText.length < MAX_ANSWER_LENGTH) {
                    answerText.value = newText
                }
                onCardChange(item.copy(question = questionText.value, answer = answerText.value))
            },
            textStyle = TextStyle(
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 4.dp)
        )
    }
}
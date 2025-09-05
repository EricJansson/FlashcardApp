package se.umu.cs.erja0092.flashcardapp.Screens

import android.annotation.SuppressLint
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import se.umu.cs.erja0092.flashcardapp.ActiveLessonLogic
import se.umu.cs.erja0092.flashcardapp.CardViewModel
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.clearActiveLessonState
import se.umu.cs.erja0092.flashcardapp.MotionSensorController
import se.umu.cs.erja0092.flashcardapp.ScreenFunctions
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.endTime
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.inActiveLesson
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.lessonEmpty
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.lessonOver
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.lessonStarted
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.showCorrectWrongButtons
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.showDialog
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.showQuestion
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.startTime
import kotlin.math.roundToInt

class ActiveLesson(val cardViewModel: CardViewModel) {
    private val answers_card_color = Color(0xFF418725)
    private val card_border_color = Color(0xFF404040)

    /**
     * This composable function is the core of the active lesson screen.
     * Manages the lesson's state, including starting and flipping cards.
     */
    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter", "UnrememberedMutableState")
    @Composable
    fun ActiveLessonScreen(navController: NavController) {
        cardViewModel.currentCardDataList = cardViewModel.cardDataDao.getAllLessonCards(cardViewModel.activeLessonId)
        val game by remember { cardViewModel::game }
        val showCorrectWrongButtons by remember { cardViewModel::showCorrectWrongButtons }
        var showingQuestion by remember { cardViewModel::showQuestion }
        var inActiveLesson by remember { cardViewModel::inActiveLesson }
        var lessonOver by remember { (cardViewModel::lessonOver) }
        var showDialog by remember { (cardViewModel::showDialog) }
        var lessonStarted by remember { (cardViewModel::lessonStarted) }
        var lessonEmpty by remember { (cardViewModel::lessonEmpty) }
        val cardList by cardViewModel.currentCardDataList.observeAsState()
        var startTime by remember { cardViewModel::startTime }
        var endTime by remember { cardViewModel::endTime }


        Log.e("debug", "LessonStarted: ${lessonStarted.value}")
        Log.e("debug", "Active lesson ID: ${cardViewModel.activeLessonId}")

        // cardList has cards -> initialize the lesson list and start the lesson
        if (!lessonStarted.value && cardList != null) {
            // Reset values from previous lessons
            showingQuestion.value = true
            showCorrectWrongButtons.value = false

            startTime.value = System.currentTimeMillis()
            game.initializeNewLesson(
                cardList!!,
                cardViewModel.lessonRepeats,
                cardViewModel.randomizeLesson,
                cardViewModel.swapAnswer
            )
            lessonStarted.value = true
        } else if (cardList != null && cardList!!.isEmpty()) {
            Log.e("debug", "Lesson is empty")
            lessonStarted.value = true
            lessonEmpty.value = true
        }

        // Intercept the back button press
        BackHandler {
            showDialog.value = true
        }

        // The main content of the ActiveLessonScreen
        Scaffold (
            topBar = {
                ScreenFunctions().CustomTopBar("Active lesson", navController, cardViewModel)
            }
        ) { innerPadding ->
            // Don't render before everything is loaded properly
            if (!lessonStarted.value) {
                Log.e("debug", "Lesson hasn't started...")
            } else if (lessonEmpty.value) { // Display message: Lesson is empty
                Log.e("debug", "Lesson is empty")
                EmptyLessonMessage()
            } else if (lessonStarted.value && !cardList.isNullOrEmpty()) {
                Log.e("debug", "Lesson starting!")
                Log.e("debug", "cardList length: ${cardList!!.size}")
                Log.e("debug", "game.cardList length: ${game.cardList.value.size}")

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .fillMaxWidth()
                            .padding(28.dp)
                    ) {
                        Text( // The card number at the top
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 24.dp),
                            text = "Card ${game.currentCardIndex.value + 1}"
                        )
                        var flashCardBackground = MaterialTheme.colorScheme.primary
                        if (!showingQuestion.value) { // Flashcard's answer side should be green
                            flashCardBackground = answers_card_color
                        }
                        if (!cardList.isNullOrEmpty()) {

                            // Displays the flashcard
                            FlashCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .padding(20.dp)
                                    .align(Alignment.CenterHorizontally)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(flashCardBackground)
                                    .clickable {
                                        cardViewModel.flipCard()
                                        game.printList(game.cardList.value, game.currentCardIndex.value)
                                        showingQuestion.value = cardViewModel.showQuestion.value
                                    },
                                showQuestion = showingQuestion.value,
                                question = cardList!![game.cardList.value[game.currentCardIndex.value]].question,
                                answer = cardList!![game.cardList.value[game.currentCardIndex.value]].answer
                            )
                        }
                        // Set Correct/Wrong buttons to Visible and clickable by default...
                        var buttonAlpha = 1f
                        var buttonClickable = true
                        // ... But hide them if the flashcard hasn't been flipped yet
                        if (!showCorrectWrongButtons.value) {
                            buttonAlpha = 0f
                            buttonClickable = false
                        }
                        // Create the Wrong/Correct buttons
                        WrongRightButtons(
                            modifier = Modifier
                                .wrapContentHeight()
                                .fillMaxWidth()
                                .padding(start = 20.dp, end = 20.dp),
                            correct = {
                                game.correctAnswer() // The only difference between correct() and wrong()
                                showingQuestion.value = true
                                showCorrectWrongButtons.value = false
                                lessonOver.value = game.showNextCard(cardList!!)
                                if (lessonOver.value) {
                                    endTime.value = System.currentTimeMillis()
                                    cardViewModel.duration = endTime.value - startTime.value
                                }
                            },
                            wrong = {
                                showingQuestion.value = true
                                showCorrectWrongButtons.value = false
                                lessonOver.value = game.showNextCard(cardList!!)
                                if (lessonOver.value) {
                                    endTime.value = System.currentTimeMillis()
                                    cardViewModel.duration = endTime.value - startTime.value
                                }
                            },
                            buttonAlpha = buttonAlpha,
                            buttonClickable = buttonClickable
                        )


                    }
                }
            }
            if (lessonOver.value) { // Overlay game over screen
                cardViewModel.cardAmount = game.totalCards.value
                cardViewModel.correctAmount = game.correctAnswers.value
                Scaffold {
                    LessonOver(cardViewModel, navController, innerPadding)
                }
            }
        }

        // Show the confirmation dialog when trying to go back
        if (showDialog.value) {
            ScreenFunctions().ConfirmExitDialog(
                "Quit lesson?",
                onConfirm = {
                    showDialog.value = false
                    inActiveLesson.value = false
                    navController.popBackStack() // Go back if confirmed
                },
                onDismiss = { showDialog.value = false } // Dismiss the dialog without going back
            )
        }
    }

    /**
     * Displays a message indicating that there are no flashcards in the lesson.
     */
    @Composable
    private fun EmptyLessonMessage() {
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            Column (modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(16.dp)
            ) {
                Text(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally),
                    text = "There are no flashcards in this lesson."
                )
            }
        }
    }


    /**
     * Displays a flashcard that shows either the question or the answer.
     * The appearance is customizable via the modifier.
     */
    @Composable
    fun FlashCard(modifier: Modifier, showQuestion: Boolean, question: String, answer: String) {
        Box (
            modifier = modifier
                .border(BorderStroke(10.dp, card_border_color), shape = RoundedCornerShape(16.dp))
        ){
            var cardText: String
            if (showQuestion) {
                if (cardViewModel.swapAnswer) {
                    cardText = answer
                } else {
                    cardText = question
                }
            } else {
                if (cardViewModel.swapAnswer) {
                    cardText = question
                } else {
                    cardText = answer
                }
            }
            if (showQuestion) {
                Text ( // Question
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(16.dp),
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onPrimary,
                    text = cardText,
                    textAlign = TextAlign.Center
                )
            } else {
                Text ( // Answer
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(16.dp),
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onPrimary,
                    text = cardText,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    /**
     * NOT IN USE
     *
     * Similar to FlashCard, but allows the card to be dragged around the screen.
     * (Intended use: Enable the ability to swipe cards left or right, as correct or false)
     */
    @Composable
    fun DraggableFlashCard(modifier: Modifier = Modifier, showQuestion: Boolean, question: String, answer: String) {
        // State to store the offset position
        var offsetX by remember { mutableStateOf(0f) }
        var offsetY by remember { mutableStateOf(0f) }

        // Modifier to handle the dragging
        val dragModifier = Modifier.pointerInput(Unit) {
            detectDragGestures { change, dragAmount ->
                change.consume() // Consume the change to prevent it from being passed to other elements
                offsetX += dragAmount.x
                offsetY += dragAmount.y
            }
        }

        Box(
            modifier = modifier
                .offset {
                    IntOffset(
                        offsetX.roundToInt(),
                        offsetY.roundToInt()
                    )
                } // Apply the offset to move the FlashCard
                .then(dragModifier), // Add the drag modifier
            contentAlignment = Alignment.Center
        ) {
            if (showQuestion) {
                Text(
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.onPrimary,
                    text = question
                )
            } else {
                Text(
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.onSurface,
                    text = answer
                )
            }
        }
    }


    /**
     * Displays "Correct" and "Wrong" buttons for the user to indicate their answer.
     * The buttons can be hidden or shown based on the buttonAlpha parameter.
     */
    @Composable
    fun WrongRightButtons(
        modifier: Modifier,
        correct: () -> Unit,
        wrong: () -> Unit,
        buttonAlpha: Float,
        buttonClickable: Boolean
    ) {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(enabled = buttonClickable) { wrong() }
                    .alpha(buttonAlpha)
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 16.dp)
                    .align(Alignment.CenterVertically)
            ) {
                Text(
                    text = "Wrong",
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
            Spacer(modifier = Modifier.width(24.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(enabled = buttonClickable) { correct() }
                    .alpha(buttonAlpha)
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 16.dp)
                    .align(Alignment.CenterVertically)

            ) {
                Text(
                    text = "Correct",
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }

    /**
     * Displays a screen indicating that the lesson is completed and
     * provides a button to navigate to the results screen.
     */
    @Composable
    fun LessonOver(cardViewModel: CardViewModel, navController: NavController, innerPadding: PaddingValues) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.align(Alignment.Center)) {
                Text(
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 8.dp),
                    text = "Lesson completed!",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(80.dp))
                Button(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally),
                    onClick = {
                        navController.navigate("results")
                }) {
                    Text(
                        modifier = Modifier
                            .padding(top = 8.dp, bottom = 8.dp),
                        text = "Finish and View Results")
                }
            }
        }
    }

    /**
     * Wraps ActiveLessonScreen() with additional functionality to handle motion sensing
     */
    @Composable
    fun ActiveLessonWithMotionSensing(
        navController: NavController
    ) {
        // Start the motion sensing when entering the composable
        val context = LocalContext.current // Get the context inside the composable

        DisposableEffect(Unit) {
            if (cardViewModel.motionSensorOn) {
                MotionSensorController.initialize(context, cardViewModel)
                MotionSensorController.startMotionSensing()
                Log.e("debug", "Motion sensor ON!")
            }
            onDispose {
                // Stop the motion sensing when leaving the composable
                MotionSensorController.stopMotionSensing()
                Log.e("debug", "Motion sensor OFF!")
            }
        }
        // The real content of this screen
        ActiveLessonScreen(navController)
    }


}


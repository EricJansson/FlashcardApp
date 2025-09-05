package se.umu.cs.erja0092.flashcardapp.Screens

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.runtime.mutableIntStateOf
import se.umu.cs.erja0092.flashcardapp.CardViewModel
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.clearActiveLessonState
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.clearStartLessonState
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.startLessonDesc
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.startLessonSelectingLesson
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.startLessonTitle
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.viewModelLessonRepeats
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.viewModelRandomizeLesson
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.viewModelSwapAnswer
import se.umu.cs.erja0092.flashcardapp.LessonData
import se.umu.cs.erja0092.flashcardapp.R
import se.umu.cs.erja0092.flashcardapp.ScreenFunctions

class StartLesson {

    /**
     * Displays the Start Lesson screen where users can select a lesson, configure lesson settings, and start the lesson.
     * Manages the saveStateHandle for selecting a lesson and displaying the correct options.
     * Allows users to set lesson-specific options such as number of repeats, swapping questions and answers, and randomization.
     */
    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    @Composable
    fun StartLessonScreen(navController: NavController, cardViewModel: CardViewModel, modifier: Modifier = Modifier) {
        val lessonList by cardViewModel.lessonDataList.observeAsState()
        val currentLesson by cardViewModel.currentLesson.observeAsState()
        var selectingLesson by remember { cardViewModel::startLessonSelectingLesson }
        var title by remember { cardViewModel::startLessonTitle }
        var desc by remember { cardViewModel::startLessonDesc }
        var selectedLessonId by remember { mutableIntStateOf(cardViewModel.activeLessonId) }
        val scrollState = rememberScrollState()
        // Used when the savedState is empty
        if (title.value == "")
            cardViewModel.title
        // Used when the savedState is empty
        if (desc.value == "")
            cardViewModel.description
        LaunchedEffect(selectedLessonId) {
            cardViewModel.updateCurrentLesson(selectedLessonId)
            cardViewModel.updateCurrentCardList(selectedLessonId)
        }
        LaunchedEffect(Unit) {
            cardViewModel.updateCurrentCardList(selectedLessonId)
        }
        Scaffold (
            topBar = {
                ScreenFunctions().CustomTopBar("Start new lesson", navController, cardViewModel)
            }
        ) { innerPadding ->
            Box (modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
            ) {
                // Selecting lesson
                    if (lessonList.isNullOrEmpty()) {  // No lessons in the Database
                        Column (modifier = modifier
                            .fillMaxSize()
                            .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Display "No lessons available" message
                            Text(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = 28.dp),
                                textAlign = TextAlign.Center,
                                text = "No lessons available",
                                fontSize = 16.sp
                            )
                        }
                    } else {
                        var topText = "Select lesson"
                        if (!selectingLesson.value) {
                            topText = ""
                        }
                        Column(
                            modifier = modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // "Select lesson" title above the list of lessons
                            Text(
                                modifier = Modifier
                                    .padding(top = 20.dp, bottom = 8.dp),
                                text = topText,
                                fontSize = 20.sp
                            )
                            // Actual list of lessons: With Title & Desc
                            lessonList?.let { list ->
                                LazyColumn(
                                    content = {
                                        itemsIndexed(list) { index: Int, lesson: LessonData ->
                                            // Display all lessons to select from
                                            if (selectingLesson.value) {
                                                // One instance of a clickable lesson
                                                LessonItem(
                                                    cardViewModel = cardViewModel,
                                                    title = lesson.title,
                                                    desc = lesson.description,
                                                    onSelect = {
                                                        // Reset all Start_new_lesson option values
                                                        cardViewModel.clearStartLessonState()

                                                        selectingLesson.value = false
                                                        title.value = lesson.title
                                                        desc.value = lesson.description
                                                        selectedLessonId = lesson.lessonId
                                                        cardViewModel.activeLessonId = lesson.lessonId

                                                        cardViewModel.updateCurrentLesson(lesson.lessonId)
                                                    }
                                                )
                                            }
                                        }
                                    }
                                )
                                // Add some space to the bottom to make it easier to see the end of the lesson list
                                if (selectingLesson.value)
                                    Spacer(modifier = Modifier.height(48.dp))
                            }
                        }
                    }
                // A lesson has been chosen. Display lesson options
                if (!selectingLesson.value) {
                    Column (modifier = modifier
                        .padding(20.dp)
                        .verticalScroll(scrollState),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Display ONLY the selected lesson, not a list of them
                        LessonItem(
                            cardViewModel = cardViewModel,
                            title = title.value,
                            desc = desc.value,
                            onSelect = {
                                selectingLesson.value = true
                                selectedLessonId = -1
                                title.value = ""
                                desc.value = ""
                            },
                            icon = R.drawable.ic_replace
                        )
                        // Start lesson button
                        Button(
                            onClick = {
                                if (currentLesson != null) {
                                    cardViewModel.clearActiveLessonState()
                                    navController.navigate("active_lesson")
                                } else {
                                    Log.e("debug", "currentLesson == null\n" +
                                            "current lessonId: ${cardViewModel.activeLessonId}")
                                }
                            },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text("Start Lesson!")
                        }
                        Log.e("debug", "    Repeats: ${cardViewModel.lessonRepeats}, " +
                                "Swap: ${cardViewModel.swapAnswer}, " +
                                "Randomize: ${cardViewModel.randomizeLesson}")
                        // All 3 options for the selected lesson
                        NumberOfRepeats(cardViewModel)
                        SwapQuestionAnswer(cardViewModel)
                        RandomizeLessonCheckbox(cardViewModel)
                    }
                }
            }
        }
    }

    /**
     * This will display the option to select a number of times the questions should be repeated.
     * The cap for repeating the lesson is between 1-5 times.
     * (Ex. In a list of 8 flashcards, repeat:2 will instead include 16 flashcards)
     */
    @Composable
    fun NumberOfRepeats(cardViewModel: CardViewModel) {
        var numberOfRepeats by remember { cardViewModel::viewModelLessonRepeats }
        Column (modifier = Modifier
            .padding(top = 12.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.primary),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .wrapContentWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Option title
                Text(
                    text = "Lesson repeats: ",
                    color = MaterialTheme.colorScheme.onPrimary
                )
                // Decrease repeats button
                Text(text = "-",
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .clickable {
                            if (numberOfRepeats.value > 1) {
                                numberOfRepeats.value--
                                cardViewModel.lessonRepeats = numberOfRepeats.value
                            }
                        }
                        .padding(start = 8.dp, end = 8.dp)
                )
                Text(
                    text = numberOfRepeats.value.toString(),
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontSize = 20.sp
                )
                // Increase repeats button
                Text(
                    text = "+",
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontSize = 20.sp,
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .clickable {
                            if (numberOfRepeats.value < 5) {
                                numberOfRepeats.value++
                                cardViewModel.lessonRepeats = numberOfRepeats.value
                            }
                        }
                )
            }
        }
    }

    /**
     * This will display the checkbox for enabling/disabling the option to
     * swap the questions with the answers. (This will not be useful for all lessons)
     */
    @Composable
    fun SwapQuestionAnswer(cardViewModel: CardViewModel) {
        var isChecked by remember { cardViewModel::viewModelSwapAnswer }
        Column (
            modifier = Modifier
                .clickable {
                    isChecked.value = !isChecked.value
                    cardViewModel.swapAnswer = isChecked.value
                }
                .padding(top = 12.dp)
                .fillMaxWidth()
                .wrapContentHeight()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.primary),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .wrapContentWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Option title
                Text(
                    text = "Swap answers",
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Checkbox(
                    checked = isChecked.value,
                    onCheckedChange = {
                        isChecked.value = !isChecked.value
                        cardViewModel.swapAnswer = isChecked.value
                    },
                    colors = CheckboxDefaults.colors(
                        checkedColor = MaterialTheme.colorScheme.onPrimary,
                        uncheckedColor = MaterialTheme.colorScheme.onPrimary,
                        checkmarkColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }
    }

    /**
     * Displays a checkbox allowing users to toggle the randomization of flashcards in the lesson.
     * Randomization will instead of showing the complete shuffled list of flashcards,
     * take 2 subsets of the lesson and stack them. This enables some flashcards in the lesson to appear
     * twice, while others might not be shown at all.
     */
    @Composable
    fun RandomizeLessonCheckbox(cardViewModel: CardViewModel) {
        var isChecked by remember { cardViewModel::viewModelRandomizeLesson }
        Column (
            modifier = Modifier
                .clickable {
                    isChecked.value = !isChecked.value
                    cardViewModel.randomizeLesson = isChecked.value
                }
                .padding(top = 12.dp)
                .fillMaxWidth()
                .wrapContentHeight()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.primary),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .wrapContentWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Option title
                Text(
                    text = "Randomize lesson",
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Checkbox(
                    checked = isChecked.value,
                    onCheckedChange = {
                        isChecked.value = !isChecked.value
                        cardViewModel.randomizeLesson = isChecked.value
                    },
                    colors = CheckboxDefaults.colors(
                        checkedColor = MaterialTheme.colorScheme.onPrimary,
                        uncheckedColor = MaterialTheme.colorScheme.onPrimary,
                        checkmarkColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }
    }

    /**
     * Displays one block element of a lesson instance. Shows the icon, title and description of a lesson
     */
    @Composable
    fun LessonItem(cardViewModel: CardViewModel, title: String, desc: String, onSelect : ()-> Unit, icon: Int = R.drawable.ic_check_mark) {
        Row(
            modifier = Modifier
                .clickable {
                    onSelect()
                }
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 8.dp)
                .shadow(
                    elevation = 4.dp,
                    shape = RoundedCornerShape(16.dp)
                )
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.primary)
                .padding(top = 12.dp, end = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                modifier = Modifier
                    .padding(8.dp),
                painter = painterResource(id = icon),
                contentDescription = "Select lesson",
                tint = MaterialTheme.colorScheme.onPrimary
            )
            val lineColor = MaterialTheme.colorScheme.onPrimary
            Column(
                modifier = Modifier
                    .drawBehind {
                        drawLine(
                            color = lineColor,
                            start = Offset(0f, 0f),
                            end = Offset(0f, size.height),
                            strokeWidth = 2.dp.toPx()
                        )
                    }
                    .padding(start = 10.dp)
            ) {
                // Title text
                Text(
                    text = title,
                    style = TextStyle(
                        fontSize = 20.sp,
                        lineHeight = 22.sp
                    ),
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                // Description text
                Text(
                    text = desc,
                    style = TextStyle(
                        fontSize = 12.sp,
                        lineHeight = 14.sp
                    ),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}
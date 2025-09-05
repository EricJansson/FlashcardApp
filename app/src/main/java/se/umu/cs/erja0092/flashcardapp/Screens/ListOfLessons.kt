package se.umu.cs.erja0092.flashcardapp.Screens

import android.annotation.SuppressLint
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import se.umu.cs.erja0092.flashcardapp.CardViewModel
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.clearCreateLessonState
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.clearEditLessonState
import se.umu.cs.erja0092.flashcardapp.LessonData
import se.umu.cs.erja0092.flashcardapp.R
import se.umu.cs.erja0092.flashcardapp.ScreenFunctions

class ListOfLessons {

    /**
     * Displays the List of Lessons screen where all available lessons are shown in a scrollable list.
     * Allows the user to view all the lessons. As well as delete them or enter the edit lesson screen by clicking a lesson.
     * A FAB is provided to enter the Create new lesson screen. Handles confirmation dialogs for deleting lessons.
     */
    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    @Composable
    fun ListOfLessonsScreen(navController: NavController, cardViewModel: CardViewModel) {
        val lessonList by cardViewModel.lessonDataList.observeAsState()
        var showDialog by remember { mutableStateOf(false) }
        cardViewModel.editingData = false

        Scaffold (
            topBar = {
                ScreenFunctions().CustomTopBar("Lesson list", navController, cardViewModel)
            }
        ) {innerPadding ->
            Box (modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
            ) {
                Column(modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .padding(12.dp)
                ) {
                    // Display all lessons in a scrollable column
                    lessonList?.let {
                        LazyColumn(
                            content = {
                                itemsIndexed(it){index: Int, item: LessonData ->
                                    LessonItem(
                                        item = item,
                                        cardViewModel = cardViewModel,
                                        navController = navController,
                                        index = index,
                                        onDelete = {
                                            cardViewModel.clearEditLessonState()
                                            cardViewModel.activeLessonId = item.lessonId
                                            showDialog = true
                                        }
                                    )
                                }
                                item {
                                    Spacer(modifier = Modifier.height(48.dp)) // Adjust the height as needed
                                }
                            }
                        )
                    }?: Text( // Display a message if there are no lessons in the database
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        text = "No lessons",
                        fontSize = 16.sp
                    )
                }
                // Create new lesson FAB
                AddNewLessonButton(
                    cardViewModel = cardViewModel,
                    navController = navController,
                    modifier = Modifier
                        .align(alignment = Alignment.BottomEnd)
                        .padding(16.dp)
                )
            }
        }
        // Show the confirmation dialog when showDialog is true
        if (showDialog) {
            ScreenFunctions().ConfirmDeleteDialog(
                "Delete lesson and all its cards?",
                onConfirm = {
                    showDialog = false
                    cardViewModel.deleteLesson(cardViewModel.activeLessonId)
                },
                onDismiss = { showDialog = false } // Dismiss the dialog without going back
            )
        }
    }

    /**
     * Displays a floating action button that navigates to the Create Lesson screen when clicked.
     * Resets any previous create lesson states, ensuring a fresh start when adding a new lesson.
     */
    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    @Composable
    fun AddNewLessonButton(
        cardViewModel: CardViewModel,
        navController: NavController,
        modifier: Modifier
    ) {
        FloatingActionButton(
            onClick = {
                cardViewModel.clearCreateLessonState()
                navController.navigate("create_lesson")
            },
            modifier = modifier,
            containerColor = MaterialTheme.colorScheme.primary
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_plus_sign),
                contentDescription = "Add lesson entry",
                tint = MaterialTheme.colorScheme.onPrimary
            )
        }
    }

    /**
     * A single instance of a lesson in the list. Displays the number, title and description of a lesson.
     * Provides a delete button to easily delete the lesson.
     */
    @Composable
    fun LessonItem(item : LessonData, onDelete : ()-> Unit, cardViewModel: CardViewModel, navController: NavController, index: Int) {
        Row(
            modifier = Modifier
                .clickable {
                    cardViewModel.activeLessonId = item.lessonId
                    cardViewModel.clearEditLessonState()
                    navController.navigate("edit_lesson")
                }
                .fillMaxWidth()
                .padding(8.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.primary)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // Lesson Title
                Text(
                    text = "${index + 1}. " + item.title,
                    modifier = Modifier.padding(4.dp),
                    style = TextStyle(
                        fontSize = 20.sp,
                        lineHeight = 22.sp
                    ),
                    color = MaterialTheme.colorScheme.onPrimary
                )
                // Lesson Description
                Text(
                    text = item.description,
                    style = TextStyle(
                        fontSize = 14.sp,
                        lineHeight = 16.sp
                    ),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
            // Delete button for the lesson
            IconButton(onClick = onDelete) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_delete_icon),
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }

}
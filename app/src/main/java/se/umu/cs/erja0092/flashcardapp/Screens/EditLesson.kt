package se.umu.cs.erja0092.flashcardapp.Screens

import android.annotation.SuppressLint
import android.print.PrintAttributes.Margins
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.draw.shadow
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
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.clearCreateCardState
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.clearEditCardState
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.editLessonDesc
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.editLessonTitle
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.isEditingDesc
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.isEditingTitle
import se.umu.cs.erja0092.flashcardapp.LessonData
import se.umu.cs.erja0092.flashcardapp.R
import se.umu.cs.erja0092.flashcardapp.ScreenFunctions
import se.umu.cs.erja0092.flashcardapp.ui.theme.FlashcardAppTheme

class EditLesson {

    private val MAX_TITLE_LENGTH = 40
    private val MAX_DESC_LENGTH = 100

    private lateinit var currentLessonData: LessonData


    /**
     * Displays the Edit Lesson screen allowing users to modify lesson details such as title and description.
     * Manages lesson editing state, handles back navigation, shows dialogs for unsaved changes, and lists every flashcard within the lesson.
     */
    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    @Composable
    fun EditLessonScreen(navController: NavController, cardViewModel: CardViewModel) {
        var showDialog by remember { mutableStateOf(false) }
        var showExitDialog by remember { mutableStateOf("none") }
        val scrollState = rememberScrollState()

        cardViewModel.newestLesson = cardViewModel.lessonDao.getNewestLesson()
        currentLessonData = LessonData("Error", ("Lesson id:\"${cardViewModel.activeLessonId}\" not found"), 0, 0, cardViewModel.activeLessonId)
        cardViewModel.currentCardDataList = cardViewModel.cardDataDao.getAllLessonCards(cardViewModel.activeLessonId)
        cardViewModel.currentLesson = cardViewModel.lessonDao.getLesson(cardViewModel.activeLessonId)
        val cardList by cardViewModel.currentCardDataList.observeAsState()
        val currentLesson by cardViewModel.currentLesson.observeAsState()

        // Handles the back buttons
        BackHandler {
            if (cardViewModel.editingData) {
                showExitDialog = "back"
            } else {
                navController.popBackStack()
            }
        }

        Scaffold (
            topBar = {
                ScreenFunctions().CustomTopBar("Edit lesson", navController, cardViewModel )
            }
        ) {innerPadding ->
            Box (modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
            ) {
                Column(modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .padding(12.dp)
                    .verticalScroll(scrollState)
                ) {
                    // Lesson details: Title & Description
                    currentLesson?.let {lesson ->
                        LessonItem(
                            cardViewModel = cardViewModel,
                            item = lesson,
                            onCardChange = { lessonData ->
                                currentLessonData = lessonData
                            }
                        )
                    }

                    // Lesson contains no flashcards in the Database
                    if (cardList.isNullOrEmpty()) {
                        Text(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = 28.dp),
                            textAlign = TextAlign.Center,
                            text = "No flashcards",
                            fontSize = 16.sp
                        )
                    } else {    // List of flashcards: Questions & Answers
                        cardList?.let { list ->
                            list.forEach {card ->
                                CardItem(
                                    item = card,
                                    // Delete button functionality
                                    onDelete = {
                                        cardViewModel.activeCardId = card.id
                                        showDialog = true
                                    },
                                    // Edit button functionality
                                    onEdit = {
                                        cardViewModel.clearEditCardState()
                                        cardViewModel.activeCardId = card.id
                                        navController.navigate("edit_card")
                                    }
                                )
                            }
                        }
                    }
                    // Same space between the last card and the bottom of the screen. Easier to acknowledge the end of the list
                    Spacer(modifier = Modifier.height(48.dp))
                }
                // Display the FAB to add new Flashcards to the lesson
                AddNewCardButton(cardViewModel, navController, Modifier
                    .align(alignment = Alignment.BottomEnd)
                    .padding(16.dp)
                    .shadow(18.dp, shape = RoundedCornerShape(8.dp))
                )
            }
        }
        if (showDialog) {
            ScreenFunctions().DialogDeleteHandler(
                cardViewModel = cardViewModel,
                onDismiss = { showDialog = false },
                onConfirm = { showDialog = false }
            )
        }
        // Shows when the user tries to go back while making changes to the Title/Description
        if (showExitDialog != "none") {
            ScreenFunctions().DialogNavigationHandler(
                cardViewModel = cardViewModel,
                navController = navController,
                navigateTo = showExitDialog,
                onDismiss = { showExitDialog = "none" },
                onConfirm = { showExitDialog = "none" }
            )
        }
    }

    /**
     * Displays the lesson item with editable fields for the title and description.
     * Supports text input, enforces length constraints, and provides save and discard options for changes made to the lesson details.
     */
    @Composable
    fun LessonItem(cardViewModel: CardViewModel, item: LessonData, onCardChange: (LessonData) -> Unit) {
        var title by remember { cardViewModel::editLessonTitle }
        var desc by remember { cardViewModel::editLessonDesc }
        var isEditingTitle by remember { cardViewModel::isEditingTitle }
        var isEditingDesc by remember { cardViewModel::isEditingDesc }
        var originalTitle by remember { mutableStateOf(currentLessonData.title) }
        var originalDesc by remember { mutableStateOf(currentLessonData.description) }

        // Used if saveStateHandle is empty
        if (!isEditingTitle.value)
            title.value = item.title

        // Used if saveStateHandle is empty
        if (!isEditingDesc.value)
            desc.value = item.description

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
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
                    text = "Title:",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Row (
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    // If the user is editing the lesson, show an interactive textfield...
                    if (isEditingTitle.value) {
                        TextField(
                            value = title.value,
                            onValueChange = { newText ->
                                // Constraints to the title text for a lesson
                                if (newText.contains('\n')) {
                                    return@TextField
                                } else if (newText.length > MAX_TITLE_LENGTH) {
                                    title.value = newText.take(MAX_TITLE_LENGTH)
                                } else if (newText.length < MAX_TITLE_LENGTH) {
                                    title.value = newText
                                }
                                onCardChange(item.copy(title = title.value))
                            },
                            textStyle = TextStyle(
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        // Save button (Checkmark)
                        IconButton(
                            onClick = {
                                cardViewModel.updateLesson(item.copy(title = title.value))
                                isEditingTitle.value = false
                                // Check if data is being edited (used for backHandler)
                                cardViewModel.editingData = (isEditingDesc.value || isEditingTitle.value)
                            },
                            modifier = Modifier.padding(0.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_check_mark),
                                contentDescription = "Save",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(0.dp)
                            )
                        }
                        // Discard changes button (Stop sign)
                        IconButton(
                            onClick = {
                                title.value = originalTitle
                                isEditingTitle.value = false
                                // Check if data is being edited (used for backHandler)
                                cardViewModel.editingData = (isEditingDesc.value || isEditingTitle.value)
                            },
                            modifier = Modifier.padding(0.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_discard_icon),
                                contentDescription = "Delete",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(0.dp)
                            )
                        }
                    } else {
                        // If the user is NOT editing the lesson, show title normally
                        Text(
                            text = title.value,
                            color =  MaterialTheme.colorScheme.onPrimary,
                            style = TextStyle(
                                fontSize = 16.sp,
                                lineHeight = 16.sp
                            ),
                            modifier = Modifier
                                .clickable {
                                    isEditingTitle.value = true
                                    // Check if data is being edited (used for backHandler)
                                    cardViewModel.editingData = (isEditingDesc.value || isEditingTitle.value)
                                    originalTitle = title.value
                                }
                                .padding(8.dp)
                                .fillMaxWidth()
                        )
                    }
                }


                Text(
                    text = "Description:",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Row (
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    // If the user is editing the lesson, show an interactive textfield...
                    if (isEditingDesc.value) {
                        TextField(
                            value = desc.value,
                            onValueChange = { newText ->
                                if (newText.contains('\n')) {
                                    return@TextField
                                } else if (newText.length > MAX_DESC_LENGTH) {
                                    desc.value = newText.take(MAX_DESC_LENGTH)
                                } else if (newText.length < MAX_DESC_LENGTH) {
                                    desc.value = newText
                                }
                                onCardChange(item.copy(description = desc.value))
                            },
                            textStyle = TextStyle(
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        // Save button (Checkmark)
                        IconButton(
                            onClick = {
                                cardViewModel.updateLesson(item.copy(description = desc.value))
                                isEditingDesc.value = false
                                // Check if data is being edited (used for backHandler)
                                cardViewModel.editingData = (isEditingDesc.value || isEditingTitle.value)
                            },
                            modifier = Modifier.padding(0.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_check_mark),
                                contentDescription = "Save",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier
                                    .padding(0.dp)
                            )
                        }
                        // Discard changes button (Stop sign)
                        IconButton(
                            onClick = {
                                desc.value = originalDesc
                                isEditingDesc.value = false
                                // Check if data is being edited (used for backHandler)
                                cardViewModel.editingData = (isEditingDesc.value || isEditingTitle.value)
                            },
                            modifier = Modifier.padding(0.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_discard_icon),
                                contentDescription = "Delete",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(0.dp)
                            )
                        }
                    } else {
                        Text(
                            text = desc.value,
                            color =  MaterialTheme.colorScheme.onPrimary,
                            style = TextStyle(
                                fontSize = 16.sp,
                                lineHeight = 16.sp
                            ),
                            modifier = Modifier
                                .clickable {
                                    isEditingDesc.value = true
                                    // Check if data is being edited (used for backHandler)
                                    cardViewModel.editingData = (isEditingDesc.value || isEditingTitle.value)
                                    originalDesc = desc.value
                                }
                                .padding(8.dp)
                                .fillMaxWidth()
                        )
                    }
                }
            }
        }
    }

    /**
     * A floating action button that allows users to add a new flashcard to the lesson.
     * Navigates to the card creation screen and clears any previous edit or create card states.
     */
    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    @Composable
    fun AddNewCardButton(cardViewModel: CardViewModel, navController: NavController, modifier: Modifier) {
        FloatingActionButton(
            onClick = {
                cardViewModel.clearEditCardState()
                cardViewModel.clearCreateCardState()
                navController.navigate("create_card")
            },
            modifier = modifier,
            containerColor = MaterialTheme.colorScheme.primary
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_plus_sign),
                contentDescription = "Add flashcard entry",
                tint = MaterialTheme.colorScheme.onPrimary
            )
        }
    }

    /**
     * Displays a card item with the question and answer details.
     * Provides options to edit or delete the flashcard.
     */
    @Composable
    fun CardItem(item : CardData, onDelete : ()-> Unit, onEdit : ()-> Unit) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .shadow(
                    elevation = 4.dp,
                    shape = RoundedCornerShape(16.dp)
                )
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.primary)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Question:",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    text = item.question,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
                Text(
                    text = "Answer:",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    text = item.answer,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
            // Edit button
            IconButton(onClick = onEdit) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_edit_icon),
                    contentDescription = "Edit",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
            // Delete button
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
package se.umu.cs.erja0092.flashcardapp

import android.annotation.SuppressLint
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import se.umu.cs.erja0092.flashcardapp.GameStateExtensions.inActiveLesson

class ScreenFunctions {

    /**
     * Desc: Displays a dialogue for the user to decide whether they want to continue
     * their navigation or not. Used when changes are made to the lessons/flashcards
     * without saving the contents.
     */
    @Composable
    fun DialogNavigationHandler(
        cardViewModel: CardViewModel,
        navController:NavController,
        navigateTo: String = "back",
        onDismiss: () -> Unit,
        onConfirm: () -> Unit
    ) {
        ConfirmExitDialog(
            "Discard any changes?",
            onConfirm = {
                cardViewModel.editingData = false
                if (navigateTo == "back") {
                    navController.popBackStack()
                } else {
                    navController.navigate(navigateTo)
                }
                onConfirm() // Notify that the dialog was confirmed
            },
            onDismiss = { onDismiss() } // Dismiss the dialog without going back
        )
    }

    /**
     * Displays a confirmation dialog with a customizable message asking the user to confirm their action.
     * Used for confirming exits or other important actions that need user attention.
     */
    @Composable
    fun ConfirmExitDialog(customMessage: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(text = "Confirm exit")
            },
            text = {
                Text(customMessage)
            },
            confirmButton = {
                Button(onClick = onConfirm) {
                    Text("Yes")
                }
            },
            dismissButton = {
                Button(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        )
    }

    /**
     * Handles the deletion confirmation dialog for a card, providing options to delete or cancel.
     * If confirmed, deletes the active card in the ViewModel.
     */
    @Composable
    fun DialogDeleteHandler(
        cardViewModel: CardViewModel,
        onDismiss: () -> Unit,
        onConfirm: () -> Unit
    ) {
        ConfirmDeleteDialog(
            "Delete card?",
            onConfirm = {
                cardViewModel.deleteCard(cardViewModel.activeCardId)
                onConfirm()  // Trigger the onConfirm callback
            },
            onDismiss = {
                onDismiss()  // Trigger the onDismiss callback
            }
        )
    }

    /**
     * Displays a confirmation dialog with a message asking the user to confirm the deletion of an item.
     */
    @Composable
    fun ConfirmDeleteDialog(customMessage: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(text = "Delete")
            },
            text = {
                Text(customMessage)
            },
            confirmButton = {
                Button(onClick = onConfirm) {
                    Text("Yes")
                }
            },
            dismissButton = {
                Button(onClick = onDismiss) {
                    Text("No")
                }
            }
        )
    }


    /**
     * Custom top app bar for the app, displaying the title and navigation icons.
     * Provides a back button with confirmation dialogs for unsaved changes or when quitting lessons.
     * Also includes a dropdown menu for additional actions like navigating to settings.
     */
    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun CustomTopBar(
        titleName: String,
        navController: NavController,
        cardViewModel: CardViewModel
    ) {
        var showExitDialog by remember { mutableStateOf(false) }
        var expanded by remember { mutableStateOf(false) } // State to control menu visibility
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            title = {
                Text(
                    text = titleName,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onPrimary)
            },
            navigationIcon = {
                if (titleName != "Flashcard app") {
                    IconButton(
                        onClick = {
                            if (cardViewModel.editingData || titleName == "Active lesson") {
                                showExitDialog = true
                            } else {
                                if (titleName == "Results")
                                    navController.popBackStack("start_lesson", inclusive = false)
                                else
                                    navController.popBackStack()
                            }
                        }
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_arrow_back),
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            },
            actions = {
                if (titleName != "Settings") {
                    IconButton(onClick = { expanded = true }) { // Show dropdown when clicked
                        Icon(
                            painter = painterResource(id = R.drawable.ic_more_vert), // Replace with your icon
                            contentDescription = "More options",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false } // Close the menu when clicked outside
                    ) {
                        DropdownMenuItem(
                            text = { Text("Settings") },
                            onClick = {
                                expanded = false
                                navController.navigate("settings")
                            }
                        )
                    }
                }
            }
        )
        if (showExitDialog) {
            var customMessage = "Discard any changes?"
            if (titleName == "Active lesson") {
                customMessage = "Quit lesson?"
            }
            ConfirmExitDialog(
                customMessage = customMessage,
                onConfirm = {
                    showExitDialog = false
                    cardViewModel.inActiveLesson.value = false
                    cardViewModel.editingData = false
                    navController.popBackStack()
                },
                onDismiss = {
                    showExitDialog = false // Dismiss the dialog without going back
                }
            )
        }
    }

}
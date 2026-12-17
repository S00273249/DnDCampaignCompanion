package ie.daniel.dndcampaigncompanion.feature.session.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ie.daniel.dndcampaigncompanion.R
import ie.daniel.dndcampaigncompanion.data.local.entity.SessionNoteEntity
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardContainerColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedCardOutlineColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedPrimaryActionContentColor
import ie.daniel.dndcampaigncompanion.ui.theme.themedTextButtonColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Displays private notes for the current profile during an active session.
 *
 * Allows the user to create, edit and delete their own session notes.
 * The JournalViewModel handles all database operations.
 *
 * The title and description can be customised so the same screen
 * can be reused for both the Player Journal and DM Notes.
 */
@Composable
fun JournalScreen(
    viewModel: JournalViewModel,
    modifier: Modifier = Modifier,
    screenTitle: String = "Session Journal",
    screenDescription: String = "Your private campaign notes"
) {
    // Collects the ViewModel's StateFlow and makes its latest value
    // available to Compose. Changes to uiState trigger recomposition.
    val uiState by viewModel.uiState.collectAsState()

    // Holds the note currently selected for editing.
    // Null means the editor is being used to create a new note.
    var selectedNote by remember {
        mutableStateOf<SessionNoteEntity?>(null)
    }

    // Controls whether the note editor dialog is visible.
    // rememberSaveable preserves this simple UI state across configuration changes.
    var showEditor by rememberSaveable {
        mutableStateOf(false)
    }

    // Controls the visibility of the delete confirmation dialog.
    var showDeleteConfirmation by remember {
        mutableStateOf(false)
    }

    // Stores the note selected for deletion until the user confirms or cancels.
    var noteToDelete by remember {
        mutableStateOf<SessionNoteEntity?>(null)
    }

    // Holds the text currently being entered into the editor.
    // This is temporary form state; the database is updated through the ViewModel.
    var noteContent by rememberSaveable {
        mutableStateOf("")
    }

    // Controls whether the editor displays its empty-content validation message.
    var showEmptyContentError by remember {
        mutableStateOf(false)
    }

    // Selects the appropriate background texture for the active theme.
    // Luminance helps determine whether the current background is light or dark.
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    val backgroundImage = if (isLightTheme) {
        R.drawable.arcane_handmade_paper_background
    } else {
        R.drawable.ember_leather_background
    }

    // Uses the shared theme helpers to style the primary New Note button.
    val newNoteButtonColors = ButtonDefaults.buttonColors(
        containerColor = themedPrimaryActionColor(),
        contentColor = themedPrimaryActionContentColor()
    )

    // Displays the editor as a dialog when creating or modifying a note.
    if (showEditor) {
        AlertDialog(
            // Prevents the dialog from being dismissed while a save is in progress.
            // When dismissed, the temporary editing state is cleared.
            onDismissRequest = {
                if (!uiState.isSaving) {
                    showEditor = false
                    selectedNote = null
                    noteContent = ""
                }
            },
            title = {
                // The dialog title changes depending on whether a note is selected.
                Text(
                    text = if (selectedNote == null) {
                        "New Note"
                    } else {
                        "Edit Note"
                    },
                    color = MaterialTheme.colorScheme.secondary
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Text field used for both creating and editing note content.
                    OutlinedTextField(
                        value = noteContent,
                        onValueChange = {
                            // Updates the local form state as the user types.
                            noteContent = it

                            // Removes the validation error as the user makes changes.
                            showEmptyContentError = false
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        placeholder = {
                            Text("Write your session notes...")
                        },
                        supportingText = {
                            // Shows either a validation message or a privacy reminder.
                            if (showEmptyContentError) {
                                Text("Note content cannot be empty.")
                            } else {
                                Text("Your notes are private to your profile.")
                            }
                        },
                        isError = showEmptyContentError,
                        shape = RoundedCornerShape(16.dp)
                    )

                    // Displays any error returned by the ViewModel during a save operation.
                    if (uiState.errorMessage != null) {
                        Text(
                            text = uiState.errorMessage.orEmpty(),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    // Prevents multiple save requests while the ViewModel is saving.
                    enabled = !uiState.isSaving,
                    onClick = {
                        // Rejects blank content before sending it to the ViewModel.
                        if (noteContent.isBlank()) {
                            showEmptyContentError = true
                        } else {
                            // Stores the current selection so the correct operation is chosen.
                            val currentNote = selectedNote

                            if (currentNote == null) {
                                // No note is selected, so create a new database record.
                                viewModel.createNote(
                                    content = noteContent,
                                    onSuccess = {
                                        // Close the editor and clear its content
                                        // after the ViewModel reports a successful save.
                                        showEditor = false
                                        noteContent = ""
                                    }
                                )
                            } else {
                                // A note is selected, so update its existing database record.
                                // Its ID identifies which note should be changed.
                                viewModel.updateNote(
                                    noteId = currentNote.id,
                                    content = noteContent,
                                    onSuccess = {
                                        showEditor = false
                                        selectedNote = null
                                        noteContent = ""
                                    }
                                )
                            }
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = themedTextButtonColor()
                    )
                ) {
                    // Shows a progress indicator while the save operation is running.
                    if (uiState.isSaving) {
                        CircularProgressIndicator()
                    } else {
                        Text("Save")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    // Prevents cancellation while the save operation is running.
                    enabled = !uiState.isSaving,
                    onClick = {
                        // Discards the current editing state without saving.
                        showEditor = false
                        selectedNote = null
                        noteContent = ""

                        // Clears any previous ViewModel error message.
                        viewModel.clearError()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = themedTextButtonColor()
                    )
                ) {
                    Text("Cancel")
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    // Displays a confirmation dialog when a note has been selected for deletion.
    // The note is only deleted after the user confirms the action.
    if (showDeleteConfirmation && noteToDelete != null) {
        AlertDialog(
            onDismissRequest = {
                // Dismisses the dialog and clears the pending deletion.
                showDeleteConfirmation = false
                noteToDelete = null
            },
            title = {
                Text(
                    text = "Delete Note?",
                    color = MaterialTheme.colorScheme.secondary
                )
            },
            text = {
                Text("Are you sure you want to delete this note? This action cannot be undone.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        // Safe call ensures deletion is only requested
                        // when a note has actually been selected.
                        noteToDelete?.let { note ->
                            viewModel.deleteNote(note.id)
                        }

                        // Closes the dialog and clears the selected note.
                        showDeleteConfirmation = false
                        noteToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = themedTextButtonColor()
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        // Cancels deletion without changing the stored note.
                        showDeleteConfirmation = false
                        noteToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = themedTextButtonColor()
                    )
                ) {
                    Text("Cancel")
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    // Places the background texture behind all existing Journal content.
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = backgroundImage),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Main screen layout containing the heading, create button
        // and the current notes list or appropriate empty/loading state.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Displays the screen heading and New Note action side by side.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Customisable title and description allow this screen
                    // to be reused in different session journal contexts.
                    Text(
                        text = screenTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )

                    Text(
                        text = screenDescription,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = {
                        // Resets the form so the new note starts with empty content.
                        selectedNote = null
                        noteContent = ""
                        showEmptyContentError = false

                        // Clears an earlier operation error before opening the editor.
                        viewModel.clearError()

                        showEditor = true
                    },
                    colors = newNoteButtonColors
                ) {
                    Text("New Note")
                }
            }

            // Displays errors outside the dialog when the editor is closed.
            // Errors inside the editor are shown within the dialog instead.
            if (uiState.errorMessage != null && !showEditor) {
                Text(
                    text = uiState.errorMessage.orEmpty(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            // Chooses which content to display based on the ViewModel state.
            when {
                // Shows a loading indicator while notes are being retrieved.
                uiState.isLoading -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Loading your notes...",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Displays an empty-state card when no notes exist.
                uiState.notes.isEmpty() -> {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = themedCardContainerColor()
                        ),
                        border = BorderStroke(
                            1.dp,
                            themedCardOutlineColor()
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "📝",
                                style = MaterialTheme.typography.displayMedium
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "No notes yet",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.secondary
                            )

                            Text(
                                text = "Keep track of important events, clues and discoveries from this session.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Provides an alternative way to create a note
                            // when the journal is currently empty.
                            OutlinedButton(
                                onClick = {
                                    // Resets the form before opening the editor.
                                    selectedNote = null
                                    noteContent = ""
                                    showEmptyContentError = false
                                    showEditor = true
                                }
                            ) {
                                Text("Create your first note")
                            }
                        }
                    }
                }

                // Displays the saved notes when the list is not empty.
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = uiState.notes,
                            // Uses the database ID as a stable key so Compose
                            // can track each note consistently as the list changes.
                            key = { note -> note.id }
                        ) { note ->
                            JournalNoteCard(
                                note = note,
                                onClick = {
                                    // Loads the selected note into the editor.
                                    selectedNote = note
                                    noteContent = note.content
                                    showEmptyContentError = false

                                    // Clears any previous error before editing.
                                    viewModel.clearError()

                                    showEditor = true
                                },
                                onDelete = {
                                    // Stores the note and opens the confirmation dialog.
                                    noteToDelete = note
                                    showDeleteConfirmation = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Displays an individual journal note.
 *
 * Clicking the card opens it for editing, while the Delete button
 * invokes a separate callback to request deletion.
 *
 * The callbacks are supplied by JournalScreen so this card
 * does not need direct access to the ViewModel.
 */
@Composable
private fun JournalNoteCard(
    note: SessionNoteEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    // Formats the stored update timestamp for display.
    // remember avoids recreating the formatter during recomposition.
    val dateFormatter = remember {
        SimpleDateFormat(
            "dd MMM yyyy, HH:mm",
            Locale.getDefault()
        )
    }

    // The entire card is clickable to open the note for editing.
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = themedCardContainerColor()
        ),
        border = BorderStroke(
            1.dp,
            themedCardOutlineColor()
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Displays the full saved note content.
            Text(
                text = note.content,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Places the last updated timestamp and Delete action
            // along the bottom of the card.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Updated ${dateFormatter.format(Date(note.updatedAt))}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Invokes the parent callback to open the delete confirmation.
                TextButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = themedTextButtonColor()
                    )
                ) {
                    Text("Delete")
                }
            }
        }
    }
}
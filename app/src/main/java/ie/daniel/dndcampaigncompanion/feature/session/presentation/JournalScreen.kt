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
    val uiState by viewModel.uiState.collectAsState()

    var selectedNote by remember {
        mutableStateOf<SessionNoteEntity?>(null)
    }

    var showEditor by rememberSaveable {
        mutableStateOf(false)
    }

    var showDeleteConfirmation by remember {
        mutableStateOf(false)
    }

    var noteToDelete by remember {
        mutableStateOf<SessionNoteEntity?>(null)
    }

    var noteContent by rememberSaveable {
        mutableStateOf("")
    }

    var showEmptyContentError by remember {
        mutableStateOf(false)
    }

    // Selects the appropriate background texture for the active theme.
    val isLightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f

    val backgroundImage = if (isLightTheme) {
        R.drawable.arcane_handmade_paper_background
    } else {
        R.drawable.ember_leather_background
    }

    val newNoteButtonColors = ButtonDefaults.buttonColors(
        containerColor = themedPrimaryActionColor(),
        contentColor = themedPrimaryActionContentColor()
    )

    if (showEditor) {
        AlertDialog(
            onDismissRequest = {
                if (!uiState.isSaving) {
                    showEditor = false
                    selectedNote = null
                    noteContent = ""
                }
            },
            title = {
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
                    OutlinedTextField(
                        value = noteContent,
                        onValueChange = {
                            noteContent = it
                            showEmptyContentError = false
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        placeholder = {
                            Text("Write your session notes...")
                        },
                        supportingText = {
                            if (showEmptyContentError) {
                                Text("Note content cannot be empty.")
                            } else {
                                Text("Your notes are private to your profile.")
                            }
                        },
                        isError = showEmptyContentError,
                        shape = RoundedCornerShape(16.dp)
                    )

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
                    enabled = !uiState.isSaving,
                    onClick = {
                        if (noteContent.isBlank()) {
                            showEmptyContentError = true
                        } else {
                            val currentNote = selectedNote

                            if (currentNote == null) {
                                viewModel.createNote(
                                    content = noteContent,
                                    onSuccess = {
                                        showEditor = false
                                        noteContent = ""
                                    }
                                )
                            } else {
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
                    colors = androidx.compose.material3.ButtonDefaults.textButtonColors(
                        contentColor = themedTextButtonColor()
                    )
                ) {
                    if (uiState.isSaving) {
                        CircularProgressIndicator()
                    } else {
                        Text("Save")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !uiState.isSaving,
                    onClick = {
                        showEditor = false
                        selectedNote = null
                        noteContent = ""
                        viewModel.clearError()
                    },
                    colors = androidx.compose.material3.ButtonDefaults.textButtonColors(
                        contentColor = themedTextButtonColor()
                    )
                ) {
                    Text("Cancel")
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    if (showDeleteConfirmation && noteToDelete != null) {
        AlertDialog(
            onDismissRequest = {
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
                        noteToDelete?.let { note ->
                            viewModel.deleteNote(note.id)
                        }

                        showDeleteConfirmation = false
                        noteToDelete = null
                    },
                    colors = androidx.compose.material3.ButtonDefaults.textButtonColors(
                        contentColor = themedTextButtonColor()
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmation = false
                        noteToDelete = null
                    },
                    colors = androidx.compose.material3.ButtonDefaults.textButtonColors(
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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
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
                        selectedNote = null
                        noteContent = ""
                        showEmptyContentError = false
                        viewModel.clearError()
                        showEditor = true
                    },
                    colors = newNoteButtonColors
                ) {
                    Text("New Note")
                }
            }

            if (uiState.errorMessage != null && !showEditor) {
                Text(
                    text = uiState.errorMessage.orEmpty(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            when {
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

                            OutlinedButton(
                                onClick = {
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

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = uiState.notes,
                            key = { note -> note.id }
                        ) { note ->
                            JournalNoteCard(
                                note = note,
                                onClick = {
                                    selectedNote = note
                                    noteContent = note.content
                                    showEmptyContentError = false
                                    viewModel.clearError()
                                    showEditor = true
                                },
                                onDelete = {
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

@Composable
private fun JournalNoteCard(
    note: SessionNoteEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val dateFormatter = remember {
        SimpleDateFormat(
            "dd MMM yyyy, HH:mm",
            Locale.getDefault()
        )
    }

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
            Text(
                text = note.content,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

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

                TextButton(
                    onClick = onDelete,
                    colors = androidx.compose.material3.ButtonDefaults.textButtonColors(
                        contentColor = themedTextButtonColor()
                    )
                ) {
                    Text("Delete")
                }
            }
        }
    }
}
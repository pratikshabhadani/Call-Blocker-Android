package pb.first_app.callblockerandroid.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import pb.first_app.callblockerandroid.data.BlockedNumber
import pb.first_app.callblockerandroid.data.BlockedNumberSort

@Composable
fun BlockedNumbersScreen(
    modifier: Modifier = Modifier,
    blockedNumbers: List<BlockedNumber>,
    message: String,
    onSortChange: (BlockedNumberSort) -> Unit,
    onRemoveNumber: (BlockedNumber) -> Unit,
    onEditNumber: (BlockedNumber, String, String?, String?) -> Unit
) {
    var sortMenuExpanded by remember { mutableStateOf(false) }
    var itemToDelete by remember { mutableStateOf<BlockedNumber?>(null) }
    var itemToEdit by remember { mutableStateOf<BlockedNumber?>(null) }
    var detailNumber by remember { mutableStateOf<BlockedNumber?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        // Message and Sort button share the same row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (message.isNotBlank()) {
                Text(
                    text = message,
                    modifier = Modifier
                        .weight(1f)
                        .semantics {
                            liveRegion = LiveRegionMode.Polite
                        },
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2
                )
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            Box {
                TextButton(
                    modifier = Modifier.heightIn(min = 48.dp),
                    onClick = { sortMenuExpanded = true }
                ) {
                    Text("Sort")
                }

                DropdownMenu(
                    expanded = sortMenuExpanded,
                    onDismissRequest = {
                        sortMenuExpanded = false
                    }
                ) {
                    DropdownMenuItem(
                        text = { Text("Newest first") },
                        onClick = {
                            onSortChange(BlockedNumberSort.NEWEST_FIRST)
                            sortMenuExpanded = false
                        }
                    )

                    DropdownMenuItem(
                        text = { Text("Oldest first") },
                        onClick = {
                            onSortChange(BlockedNumberSort.OLDEST_FIRST)
                            sortMenuExpanded = false
                        }
                    )

                    DropdownMenuItem(
                        text = { Text("Title A-Z") },
                        onClick = {
                            onSortChange(BlockedNumberSort.TITLE_A_TO_Z)
                            sortMenuExpanded = false
                        }
                    )

                    DropdownMenuItem(
                        text = { Text("Title Z-A") },
                        onClick = {
                            onSortChange(BlockedNumberSort.TITLE_Z_TO_A)
                            sortMenuExpanded = false
                        }
                    )
                }
            }
        }

        // Small gap between the row and the list
        Spacer(modifier = Modifier.height(4.dp))

        if (blockedNumbers.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 24.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Text("No blocked numbers yet")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = blockedNumbers,
                    key = { it.id }
                ) { blockedNumber ->

                    val title =
                        blockedNumber.title?.takeIf { it.isNotBlank() }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                detailNumber = blockedNumber
                            }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (title != null) {
                                    Text(
                                        text = title,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary,
                                        softWrap = true
                                    )
                                } else {
                                    Text(
                                        text = "No title",
                                        fontStyle = FontStyle.Italic,
                                        fontWeight = FontWeight.Normal,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        softWrap = true
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = blockedNumber.phoneNumber,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.fillMaxWidth(),
                                    softWrap = true
                                )

                                if (!blockedNumber.note.isNullOrBlank()) {
                                    Text(
                                        text = blockedNumber.note,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontStyle = FontStyle.Italic,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(top = 4.dp),
                                        softWrap = true
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    modifier = Modifier.heightIn(min = 48.dp),
                                    onClick = {
                                        itemToEdit = blockedNumber
                                    }
                                ) {
                                    Text("Edit")
                                }

                                TextButton(
                                    modifier = Modifier.heightIn(min = 48.dp),
                                    onClick = {
                                        itemToDelete = blockedNumber
                                    }
                                ) {
                                    Text("Delete")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Details dialog
    detailNumber?.let { item ->
        val title = item.title?.takeIf { it.isNotBlank() }
        val note = item.note?.takeIf { it.isNotBlank() }

        AlertDialog(
            onDismissRequest = {
                detailNumber = null
            },
            title = {
                if (title != null) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                } else {
                    Text(
                        text = "No title",
                        style = MaterialTheme.typography.titleLarge,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 400.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "PHONE NUMBER",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            text = item.phoneNumber,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            softWrap = true
                        )
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "NOTE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            text = note ?: "No note added",
                            style = MaterialTheme.typography.bodyMedium,
                            fontStyle = if (note == null) {
                                FontStyle.Italic
                            } else {
                                FontStyle.Normal
                            },
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            softWrap = true
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    modifier = Modifier.heightIn(min = 48.dp),
                    onClick = {
                        detailNumber = null
                    }
                ) {
                    Text("Close")
                }
            }
        )
    }

    // Edit dialog
    itemToEdit?.let { item ->
        var number by remember(item.id) {
            mutableStateOf(item.phoneNumber)
        }

        var title by remember(item.id) {
            mutableStateOf(item.title.orEmpty())
        }

        var note by remember(item.id) {
            mutableStateOf(item.note.orEmpty())
        }

        AlertDialog(
            onDismissRequest = {
                itemToEdit = null
            },
            title = {
                Text("Edit blocked number")
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 400.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = number,
                        onValueChange = {
                            number = it
                        },
                        label = {
                            Text("Phone number")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it.take(20)
                        },
                        label = {
                            Text("Title (optional)")
                        },
                        supportingText = {
                            Text("${title.length}/20")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = note,
                        onValueChange = {
                            if (it.length <= 100) {
                                note = it
                            }
                        },
                        label = {
                            Text("Note (optional)")
                        },
                        supportingText = {
                            Text("${note.length}/100")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    modifier = Modifier.heightIn(min = 48.dp),
                    onClick = {
                        onEditNumber(
                            item,
                            number,
                            title.ifBlank { null },
                            note.ifBlank { null }
                        )
                        itemToEdit = null
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(
                    modifier = Modifier.heightIn(min = 48.dp),
                    onClick = {
                        itemToEdit = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // Delete confirmation dialog
    itemToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = {
                itemToDelete = null
            },
            title = {
                Text("Delete blocked number?")
            },
            text = {
                Text("Remove ${item.phoneNumber} from the blocked list?")
            },
            confirmButton = {
                TextButton(
                    modifier = Modifier.heightIn(min = 48.dp),
                    onClick = {
                        onRemoveNumber(item)
                        itemToDelete = null
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    modifier = Modifier.heightIn(min = 48.dp),
                    onClick = {
                        itemToDelete = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
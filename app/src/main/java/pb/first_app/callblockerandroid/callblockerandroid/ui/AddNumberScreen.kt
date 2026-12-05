
package pb.first_app.callblockerandroid.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun AddNumberScreen(
    phoneNumber: String,
    onPhoneNumberChange: (String) -> Unit,
    message: String,
    onAddNumber: (String, String?, String?) -> Unit
) {
    var validationMessage by remember {
        mutableStateOf("")
    }

    var showDetailsDialog by remember {
        mutableStateOf(false)
    }

    var pendingNumber by remember {
        mutableStateOf("")
    }

    var title by remember {
        mutableStateOf("")
    }

    var note by remember {
        mutableStateOf("")
    }

    val haptic = LocalHapticFeedback.current

    fun validateNumber() {
        validationMessage = ""

        if (phoneNumber.isEmpty()) {
            validationMessage = "Please enter a phone number"
            return
        }

        val validCharacters = phoneNumber.all {
            it in '0'..'9' ||
                    it == '+' ||
                    it == '-' ||
                    it == '(' ||
                    it == ')'
        }

        val plusIsValid =
            phoneNumber.count { it == '+' } <= 1 &&
                    (!phoneNumber.contains('+') ||
                            phoneNumber.startsWith('+'))

        if (!validCharacters || !plusIsValid) {
            validationMessage =
                "Enter a valid number. Type the country code directly before the number without spaces."
            return
        }

        val digits = phoneNumber.filter {
            it in '0'..'9'
        }

        if (digits.isEmpty()) {
            validationMessage = "Please enter a phone number"
            return
        }

        pendingNumber = digits
        title = ""
        note = ""
        showDetailsDialog = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Add a number to block",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = phoneNumber,
                onValueChange = {
                    validationMessage = ""
                    onPhoneNumberChange(it)
                },
                label = {
                    Text("Phone number")
                },
                placeholder = {
                    Text("Enter phone number")
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone
                ),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    haptic.performHapticFeedback(
                        HapticFeedbackType.LongPress
                    )
                    validateNumber()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
            ) {
                Text("Add Number")
            }

            val displayedMessage =
                validationMessage.ifEmpty { message }

            if (displayedMessage.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = displayedMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.semantics {
                        liveRegion = LiveRegionMode.Polite
                    }
                )
            }
        }
    }

    if (showDetailsDialog) {
        AlertDialog(
            onDismissRequest = {
                showDetailsDialog = false
            },
            title = {
                Text("Add details (optional)")
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 400.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                        },
                        label = {
                            Text("Title")
                        },
                        placeholder = {
                            Text("e.g. Unknown caller")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = note,
                        onValueChange = {
                            if (it.length <= 100) {
                                note = it
                            }
                        },
                        label = {
                            Text("Note")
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
                    onClick = {
                        haptic.performHapticFeedback(
                            HapticFeedbackType.LongPress
                        )

                        onAddNumber(
                            pendingNumber,
                            title.trim().ifEmpty { null },
                            note.trim().ifEmpty { null }
                        )

                        showDetailsDialog = false
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        haptic.performHapticFeedback(
                            HapticFeedbackType.LongPress
                        )

                        onAddNumber(
                            pendingNumber,
                            null,
                            null
                        )

                        showDetailsDialog = false
                    }
                ) {
                    Text("Save number only")
                }
            }
        )
    }
}

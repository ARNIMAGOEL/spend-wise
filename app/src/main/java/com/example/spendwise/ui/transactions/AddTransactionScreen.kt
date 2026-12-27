
package com.example.spendwise.ui.transactions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    onBackClick: () -> Unit,
    viewModel: TransactionViewModel = viewModel()
) {

    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf(System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var transactionType by remember { mutableStateOf("EXPENSE") }
    var categoryExpanded by remember { mutableStateOf(false) }

    var titleError by remember { mutableStateOf(false) }
    var amountError by remember { mutableStateOf(false) }
    var categoryError by remember { mutableStateOf(false) }

    val uiState by viewModel.uiState.collectAsState()

    val isSaving =
        uiState is TransactionUiState.Loading

    val errorMessage =
        (uiState as? TransactionUiState.Error)?.message

    val categories =
        if (transactionType == "EXPENSE") {
            listOf(
                "Food",
                "Transport",
                "Shopping",
                "Bills",
                "Entertainment",
                "Health",
                "Education",
                "Travel",
                "Other"
            )
        } else {
            listOf(
                "Salary",
                "Freelance",
                "Business",
                "Investment",
                "Gift",
                "Other"
            )
        }

    val formattedDate = remember(selectedDate) {
        SimpleDateFormat(
            "dd MMM yyyy",
            Locale.getDefault()
        ).format(Date(selectedDate))
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        item {

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Add Transaction",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Record your income or expense",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))
        }

        // Firebase / Room error
        if (errorMessage != null) {

            item {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        Text(
                            text = "Unable to save transaction",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(
                            modifier = Modifier.height(4.dp)
                        )

                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Spacer(
                            modifier = Modifier.height(8.dp)
                        )

                        TextButton(
                            onClick = {
                                viewModel.clearError()
                            }
                        ) {
                            Text("Dismiss")
                        }
                    }
                }
            }
        }

        item {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        text = "Transaction Details",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            titleError = false
                        },
                        label = {
                            Text("Title")
                        },
                        placeholder = {
                            Text("e.g. Grocery shopping")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        isError = titleError,
                        supportingText = {
                            if (titleError) {
                                Text("Title cannot be empty")
                            }
                        }
                    )

                    OutlinedTextField(
                        value = amount,
                        onValueChange = {
                            amount = it
                            amountError = false
                        },
                        label = {
                            Text("Amount")
                        },
                        placeholder = {
                            Text("e.g. 500")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        isError = amountError,
                        supportingText = {
                            if (amountError) {
                                Text("Enter a valid amount greater than 0")
                            }
                        }
                    )

                    Text(
                        text = "Transaction Type",
                        style = MaterialTheme.typography.labelLarge
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        if (transactionType == "EXPENSE") {

                            Button(
                                onClick = {
                                    transactionType = "EXPENSE"
                                    category = ""
                                    categoryError = false
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Expense")
                            }

                            OutlinedButton(
                                onClick = {
                                    transactionType = "INCOME"
                                    category = ""
                                    categoryError = false
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Income")
                            }

                        } else {

                            OutlinedButton(
                                onClick = {
                                    transactionType = "EXPENSE"
                                    category = ""
                                    categoryError = false
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Expense")
                            }

                            Button(
                                onClick = {
                                    transactionType = "INCOME"
                                    category = ""
                                    categoryError = false
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Income")
                            }
                        }
                    }

                    ExposedDropdownMenuBox(
                        expanded = categoryExpanded,
                        onExpandedChange = {
                            categoryExpanded = !categoryExpanded
                        }
                    ) {

                        OutlinedTextField(
                            value = category,
                            onValueChange = {},
                            readOnly = true,
                            label = {
                                Text("Category")
                            },
                            placeholder = {
                                Text("Select category")
                            },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(
                                    expanded = categoryExpanded
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            isError = categoryError,
                            supportingText = {
                                if (categoryError) {
                                    Text("Please select a category")
                                }
                            }
                        )

                        ExposedDropdownMenu(
                            expanded = categoryExpanded,
                            onDismissRequest = {
                                categoryExpanded = false
                            }
                        ) {

                            categories.forEach { item ->

                                DropdownMenuItem(
                                    text = {
                                        Text(item)
                                    },
                                    onClick = {
                                        category = item
                                        categoryExpanded = false
                                        categoryError = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            showDatePicker = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isSaving
                    ) {
                        Text("Date: $formattedDate")
                    }

                    OutlinedTextField(
                        value = note,
                        onValueChange = {
                            note = it
                        },
                        label = {
                            Text("Note (optional)")
                        },
                        placeholder = {
                            Text("Add a note")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        enabled = !isSaving
                    )
                }
            }
        }

        item {

            Button(
                onClick = {

                    val amountValue =
                        amount.toDoubleOrNull()

                    titleError =
                        title.isBlank()

                    amountError =
                        amountValue == null ||
                                amountValue <= 0

                    categoryError =
                        category.isBlank()

                    if (
                        !titleError &&
                        !amountError &&
                        !categoryError
                    ) {

                        viewModel.insertTransaction(
                            title = title.trim(),
                            amount = amountValue!!,
                            type = transactionType,
                            category = category,
                            note = note.trim(),
                            date = selectedDate,
                            onComplete = onBackClick
                        )
                    }
                },
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {

                if (isSaving) {

                    CircularProgressIndicator(
                        modifier = Modifier.height(20.dp),
                        strokeWidth = 2.dp
                    )

                } else {

                    Text("Save Transaction")
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            OutlinedButton(
                onClick = onBackClick,
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Cancel")
            }

            Spacer(modifier = Modifier.height(60.dp))
        }
    }

    if (showDatePicker) {

        val datePickerState =
            rememberDatePickerState(
                initialSelectedDateMillis = selectedDate
            )

        DatePickerDialog(
            onDismissRequest = {
                showDatePicker = false
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        datePickerState
                            .selectedDateMillis
                            ?.let {
                                selectedDate = it
                            }

                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        showDatePicker = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        ) {

            DatePicker(
                state = datePickerState
            )
        }
    }
}

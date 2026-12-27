
package com.example.spendwise.ui.transactions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun EditTransactionScreen(
    transactionId: String,
    onBackClick: () -> Unit,
    viewModel: TransactionViewModel = viewModel()
) {

    val transaction by viewModel
        .getTransaction(transactionId)
        .collectAsState(initial = null)

    val uiState by viewModel.uiState.collectAsState()

    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    var titleError by remember { mutableStateOf(false) }
    var amountError by remember { mutableStateOf(false) }
    var categoryError by remember { mutableStateOf(false) }

    val isSaving =
        uiState is TransactionUiState.Loading

    val errorMessage =
        (uiState as? TransactionUiState.Error)?.message

    LaunchedEffect(transaction) {

        transaction?.let {

            title = it.title
            amount = it.amount.toString()
            category = it.category
            note = it.note
        }
    }

    if (transaction == null) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {

            Text(
                text = "Loading transaction...",
                style = MaterialTheme.typography.bodyLarge
            )
        }

        return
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
                text = "Edit Transaction",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Update your transaction details",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))
        }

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
                            text = "Unable to update transaction",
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
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        enabled = !isSaving,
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
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        enabled = !isSaving,
                        isError = amountError,
                        supportingText = {
                            if (amountError) {
                                Text("Enter a valid amount greater than 0")
                            }
                        }
                    )

                    OutlinedTextField(
                        value = category,
                        onValueChange = {
                            category = it
                            categoryError = false
                        },
                        label = {
                            Text("Category")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        enabled = !isSaving,
                        isError = categoryError,
                        supportingText = {
                            if (categoryError) {
                                Text("Category cannot be empty")
                            }
                        }
                    )

                    OutlinedTextField(
                        value = note,
                        onValueChange = {
                            note = it
                        },
                        label = {
                            Text("Note (optional)")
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

                        viewModel.updateTransaction(
                            transaction = transaction!!.copy(
                                title = title.trim(),
                                amount = amountValue!!,
                                category = category.trim(),
                                note = note.trim()
                            ),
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

                    Text("Save Changes")
                }
            }

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            OutlinedButton(
                onClick = onBackClick,
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Cancel")
            }

            Spacer(
                modifier = Modifier.height(60.dp)
            )
        }
    }
}

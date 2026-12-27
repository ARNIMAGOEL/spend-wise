
package com.example.spendwise.ui.budget

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun BudgetScreen(
    onBackClick: () -> Unit,
    viewModel: BudgetViewModel = viewModel()
) {
    val budgets by viewModel.budgets.collectAsState()
    val categoryExpenses by viewModel.categoryExpenses.collectAsState()
    val uiState by viewModel.uiState.collectAsState()

    val isLoading = uiState is BudgetUiState.Loading
    val errorMessage = (uiState as? BudgetUiState.Error)?.message

    var showDialog by remember { mutableStateOf(false) }
    var editingBudgetId by remember { mutableStateOf<Int?>(null) }
    var category by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }

    var categoryError by remember { mutableStateOf(false) }
    var amountError by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (!isLoading) {
                        category = ""
                        amount = ""
                        editingBudgetId = null
                        categoryError = false
                        amountError = false
                        showDialog = true
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Budget"
                )
            }
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {

            TextButton(
                onClick = onBackClick,
                enabled = !isLoading
            ) {
                Text("← Dashboard")
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Monthly Budgets",
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                text = "Plan your spending and stay on track",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (errorMessage != null) {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Something went wrong",
                            style = MaterialTheme.typography.titleMedium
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

                Spacer(
                    modifier = Modifier.height(12.dp)
                )
            }

            if (budgets.isEmpty()) {

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            text = "No budgets yet",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Spacer(
                            modifier = Modifier.height(6.dp)
                        )

                        Text(
                            text = "Create a monthly budget for categories like Food, Travel or Shopping.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(
                            modifier = Modifier.height(16.dp)
                        )

                        Button(
                            onClick = {
                                category = ""
                                amount = ""
                                editingBudgetId = null
                                categoryError = false
                                amountError = false
                                showDialog = true
                            },
                            enabled = !isLoading
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null
                            )

                            Spacer(
                                modifier = Modifier.width(4.dp)
                            )

                            Text("Create Budget")
                        }
                    }
                }

            } else {

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    items(
                        items = budgets,
                        key = { it.id }
                    ) { budget ->

                        BudgetCard(
                            category = budget.category,
                            amount = budget.amount,
                            spent = categoryExpenses[budget.id] ?: 0.0,

                            onEdit = {
                                if (!isLoading) {
                                    category = budget.category
                                    amount = budget.amount.toString()
                                    editingBudgetId = budget.id
                                    categoryError = false
                                    amountError = false
                                    showDialog = true
                                }
                            },

                            onDelete = {
                                if (!isLoading) {
                                    viewModel.deleteBudget(budget)
                                }
                            },

                            enabled = !isLoading
                        )
                    }

                    item {
                        Spacer(
                            modifier = Modifier.height(72.dp)
                        )
                    }
                }
            }
        }
    }

    if (showDialog) {

        AlertDialog(
            onDismissRequest = {
                if (!isLoading) {
                    showDialog = false
                }
            },

            title = {
                Text(
                    if (editingBudgetId == null)
                        "Create Budget"
                    else
                        "Edit Budget"
                )
            },

            text = {
                Column {

                    OutlinedTextField(
                        value = category,
                        onValueChange = {
                            category = it
                            categoryError = false
                        },
                        label = {
                            Text("Category")
                        },
                        placeholder = {
                            Text("e.g. Food")
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading,
                        isError = categoryError,
                        supportingText = {
                            if (categoryError) {
                                Text("Category cannot be empty")
                            }
                        }
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    OutlinedTextField(
                        value = amount,
                        onValueChange = {
                            amount = it
                            amountError = false
                        },
                        label = {
                            Text("Budget Amount")
                        },
                        placeholder = {
                            Text("e.g. 5000")
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading,
                        isError = amountError,
                        supportingText = {
                            if (amountError) {
                                Text("Enter an amount greater than 0")
                            }
                        }
                    )
                }
            },

            confirmButton = {
                Button(
                    onClick = {

                        val budgetAmount =
                            amount.toDoubleOrNull()

                        categoryError =
                            category.isBlank()

                        amountError =
                            budgetAmount == null ||
                                    budgetAmount <= 0

                        if (
                            !categoryError &&
                            !amountError
                        ) {

                            if (editingBudgetId == null) {

                                viewModel.addBudget(
                                    category = category.trim(),
                                    amount = budgetAmount!!
                                )

                            } else {

                                val existingBudget =
                                    budgets.firstOrNull {
                                        it.id == editingBudgetId
                                    }

                                if (existingBudget != null) {
                                    viewModel.updateBudget(
                                        existingBudget,
                                        category.trim(),
                                        budgetAmount!!
                                    )
                                }
                            }

                            showDialog = false
                        }
                    },
                    enabled = !isLoading
                ) {

                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.height(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Save")
                    }
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        if (!isLoading) {
                            showDialog = false
                        }
                    },
                    enabled = !isLoading
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun BudgetCard(
    category: String,
    amount: Double,
    spent: Double,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    enabled: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = category,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(
                        modifier = Modifier.height(4.dp)
                    )

                    Text(
                        text = "Budget  •  ₹%.2f".format(amount),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = onEdit,
                    enabled = enabled
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Budget"
                    )
                }

                IconButton(
                    onClick = onDelete,
                    enabled = enabled
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Budget"
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            val progress =
                if (amount > 0) {
                    (spent / amount)
                        .toFloat()
                        .coerceIn(0f, 1f)
                } else {
                    0f
                }

            val remaining = amount - spent

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Text(
                    text = "₹%.2f spent".format(spent),
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = if (remaining >= 0) {
                        "₹%.2f left".format(remaining)
                    } else {
                        "₹%.2f over".format(-remaining)
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

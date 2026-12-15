package com.local.smsinterceptor.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.local.smsinterceptor.data.Transaction
import com.local.smsinterceptor.ui.theme.ErrorRed
import com.local.smsinterceptor.ui.theme.PrimaryPurple
import com.local.smsinterceptor.ui.theme.SecondaryTeal
import com.local.smsinterceptor.ui.theme.SuccessGreen
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    transactions: List<Transaction>,
    isSyncing: Boolean,
    onSyncClicked: () -> Unit,
    onUpdateTransaction: (Transaction) -> Unit,
    onDeleteTransaction: (Transaction) -> Unit,
    onDeleteAllTransactions: () -> Unit
) {
    val context = LocalContext.current
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedTransaction by remember { mutableStateOf<Transaction?>(null) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    // Stats calculations
    val totalSpent = transactions.filter { it.isParsedSuccessfully && it.amount != null }.sumOf { it.amount!! }
    val totalCount = transactions.size
    val parsedCount = transactions.count { it.isParsedSuccessfully }
    val parsedRate = if (totalCount > 0) (parsedCount.toFloat() / totalCount * 100).toInt() else 100

    // Filter transactions
    val filteredTransactions = transactions.filter { tx ->
        tx.merchant?.contains(searchQuery, ignoreCase = true) == true ||
        tx.sender.contains(searchQuery, ignoreCase = true) ||
        tx.body.contains(searchQuery, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // App header & CSV Export button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "SMS Interceptor",
                    style = MaterialTheme.typography.titleLarge,
                    color = PrimaryPurple,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Privacy-first financial tracker",
                    style = MaterialTheme.typography.labelMedium
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isSyncing) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .padding(8.dp)
                            .size(24.dp),
                        color = SecondaryTeal,
                        strokeWidth = 2.dp
                    )
                } else {
                    IconButton(onClick = onSyncClicked) {
                        Icon(
                            imageVector = Icons.Default.Sync,
                            contentDescription = "Sync Past SMS",
                            tint = SecondaryTeal
                        )
                    }
                }



                IconButton(onClick = { showDeleteConfirmDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = "Clear all",
                        tint = ErrorRed
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Stats Cards Layout
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Total Spent Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Column {
                        Text("Total Spent", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
                        Text(
                            text = String.format("Rs. %.2f", totalSpent),
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

        }

        Spacer(modifier = Modifier.height(16.dp))

        // Search & Filter Row
        TextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search by merchant, bank or body...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp)),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                disabledContainerColor = MaterialTheme.colorScheme.surface,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))



        // Transactions list
        if (filteredTransactions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (searchQuery.isNotEmpty()) "No matching transactions found" else "No messages intercepted yet.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredTransactions, key = { it.id }) { tx ->
                    TransactionItem(transaction = tx, onClick = { selectedTransaction = tx })
                }
            }
        }
    }

    // Confirmation dialog for clearing database
    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = { Text("Clear All Data") },
            text = { Text("Are you sure you want to delete all transaction records? This action is local and cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteAllTransactions()
                        showDeleteConfirmDialog = false
                    }
                ) {
                    Text("Delete All", color = ErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Detail and Edit Modal Sheet
    selectedTransaction?.let { tx ->
        TransactionDetailDialog(
            transaction = tx,
            onDismiss = { selectedTransaction = null },
            onSave = { updated ->
                onUpdateTransaction(updated)
                selectedTransaction = null
            },
            onDelete = {
                onDeleteTransaction(it)
                selectedTransaction = null
            }
        )
    }
}



@Composable
fun TransactionItem(transaction: Transaction, onClick: () -> Unit) {
    val dateStr = try {
        val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
        sdf.format(Date(transaction.timestamp))
    } catch (e: Exception) {
        "Unknown Date"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Indicator Icon (Success vs Failed)
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (transaction.isParsedSuccessfully) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.errorContainer
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (transaction.isParsedSuccessfully) Icons.Default.TrendingDown else Icons.Default.Warning,
                        contentDescription = null,
                        tint = if (transaction.isParsedSuccessfully) SecondaryTeal else ErrorRed,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = if (transaction.isParsedSuccessfully) (transaction.merchant ?: "Unknown Merchant") else transaction.sender,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        text = if (transaction.isParsedSuccessfully) "From ${transaction.sender}" else "Parsing Failed",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (transaction.isParsedSuccessfully) MaterialTheme.colorScheme.onSurfaceVariant else ErrorRed.copy(alpha = 0.8f)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                if (transaction.isParsedSuccessfully && transaction.amount != null) {
                    Text(
                        text = String.format("Rs. %.2f", transaction.amount),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = SecondaryTeal
                    )
                } else {
                    Text(
                        text = "--",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailDialog(
    transaction: Transaction,
    onDismiss: () -> Unit,
    onSave: (Transaction) -> Unit,
    onDelete: (Transaction) -> Unit
) {
    var editMode by remember { mutableStateOf(false) }
    var merchant by remember { mutableStateOf(transaction.merchant ?: "") }
    var amountStr by remember { mutableStateOf(transaction.amount?.toString() ?: "") }
    var date by remember { mutableStateOf(transaction.date ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (editMode) "Edit Transaction" else "Transaction Details",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (editMode) {
                    OutlinedTextField(
                        value = merchant,
                        onValueChange = { merchant = it },
                        label = { Text("Merchant") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it },
                        label = { Text("Amount (Rs.)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text("Date") },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    DetailRow(label = "Sender Bank", value = transaction.sender)
                    DetailRow(
                        label = "Extracted Merchant",
                        value = transaction.merchant ?: "Failed to extract",
                        valueColor = if (transaction.merchant != null) SecondaryTeal else ErrorRed
                    )
                    DetailRow(
                        label = "Extracted Amount",
                        value = transaction.amount?.let { "Rs. $it" } ?: "Failed to extract",
                        valueColor = if (transaction.amount != null) SecondaryTeal else ErrorRed
                    )
                    DetailRow(
                        label = "Extracted Date",
                        value = transaction.date ?: "Failed to extract",
                        valueColor = if (transaction.date != null) MaterialTheme.colorScheme.onSurface else ErrorRed
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Raw SMS Message",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = transaction.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        },
        confirmButton = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (editMode) {
                    TextButton(onClick = {
                        val parsedAmt = amountStr.toDoubleOrNull()
                        onSave(
                            transaction.copy(
                                merchant = merchant.ifBlank { null },
                                amount = parsedAmt,
                                date = date.ifBlank { null },
                                isParsedSuccessfully = merchant.isNotBlank() && parsedAmt != null
                            )
                        )
                    }) {
                        Text("Save", color = SecondaryTeal)
                    }
                    TextButton(onClick = { editMode = false }) {
                        Text("Cancel")
                    }
                } else {
                    TextButton(onClick = { editMode = true }) {
                        Text("Edit", color = PrimaryPurple)
                    }
                    TextButton(onClick = { onDelete(transaction) }) {
                        Text("Delete", color = ErrorRed)
                    }
                    TextButton(onClick = onDismiss) {
                        Text("Close")
                    }
                }
            }
        }
    )
}

@Composable
fun DetailRow(label: String, value: String, valueColor: Color = MaterialTheme.colorScheme.onSurface) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, color = valueColor, fontWeight = FontWeight.Bold)
    }
}

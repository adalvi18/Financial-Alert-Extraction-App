package com.local.smsinterceptor.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.local.smsinterceptor.data.Bill
import com.local.smsinterceptor.ui.theme.ErrorRed
import com.local.smsinterceptor.ui.theme.PrimaryPurple
import com.local.smsinterceptor.ui.theme.SecondaryTeal
import com.local.smsinterceptor.ui.theme.SuccessGreen
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import com.local.smsinterceptor.utils.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillsScreen(
    bills: List<Bill>,
    onMarkAsPaid: (Bill) -> Unit,
    onDeleteBill: (Bill) -> Unit
) {
    var overdueLimit by remember { mutableStateOf(7) }

    val unpaidBills = remember(bills, overdueLimit) {
        bills.filter { !it.isPaid }.mapNotNull { bill ->
            val overdueDays = DateUtils.getDaysOverdue(bill.dueDate)
            if (overdueDays != null && overdueDays > 30) {
                null // Hard limit: older than 1 month
            } else if (overdueDays != null && overdueDays > overdueLimit) {
                null // Filtered out by the chip
            } else {
                Pair(bill, overdueDays ?: -999) // Push unparseable dates to the bottom
            }
        }.sortedByDescending { it.second }.map { it.first }
    }
    
    val paidBills = bills.filter { it.isPaid }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Credit Card Bills",
            style = MaterialTheme.typography.titleLarge,
            color = PrimaryPurple,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = "Never miss a due date",
            style = MaterialTheme.typography.labelMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Overdue Filter Chips
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Keep Overdue:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            FilterChip(
                selected = overdueLimit == 7,
                onClick = { overdueLimit = 7 },
                label = { Text("7 Days") }
            )
            FilterChip(
                selected = overdueLimit == 14,
                onClick = { overdueLimit = 14 },
                label = { Text("14 Days") }
            )
            FilterChip(
                selected = overdueLimit == 21,
                onClick = { overdueLimit = 21 },
                label = { Text("21 Days") }
            )
            FilterChip(
                selected = overdueLimit == 30,
                onClick = { overdueLimit = 30 },
                label = { Text("1 Month") }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (bills.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No bills intercepted yet.")
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (unpaidBills.isNotEmpty()) {
                    item {
                        Text("Unpaid Bills", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    items(unpaidBills, key = { it.id }) { bill ->
                        BillItem(bill = bill, onMarkAsPaid = { onMarkAsPaid(bill) }, onDelete = { onDeleteBill(bill) })
                    }
                }

                if (paidBills.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Paid", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    items(paidBills, key = { it.id }) { bill ->
                        BillItem(bill = bill, onMarkAsPaid = {}, onDelete = { onDeleteBill(bill) })
                    }
                }
            }
        }
    }
}

@Composable
fun BillItem(bill: Bill, onMarkAsPaid: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (bill.isPaid) Icons.Default.CheckCircle else Icons.Default.Warning,
                        contentDescription = null,
                        tint = if (bill.isPaid) SuccessGreen else ErrorRed,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = bill.cardName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                val overdueDays = if (!bill.isPaid) DateUtils.getDaysOverdue(bill.dueDate) else null
                val dueText = if (overdueDays != null && overdueDays > 0) {
                    "Overdue by $overdueDays days (${bill.dueDate})"
                } else {
                    "Due: ${bill.dueDate}"
                }
                
                val dueColor = if (bill.isPaid) MaterialTheme.colorScheme.onSurfaceVariant 
                else if (overdueDays != null && overdueDays > 0) ErrorRed 
                else MaterialTheme.colorScheme.onSurface

                Text(
                    text = dueText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = dueColor,
                    fontWeight = if (overdueDays != null && overdueDays > 0) FontWeight.Bold else FontWeight.Normal
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Rs. ${bill.amountDue}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (bill.isPaid) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                )
                if (!bill.isPaid) {
                    TextButton(onClick = onMarkAsPaid, contentPadding = PaddingValues(0.dp)) {
                        Text("Mark Paid", fontSize = 12.sp, color = SuccessGreen)
                    }
                }
            }
        }
    }
}

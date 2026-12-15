package com.local.smsinterceptor.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.local.smsinterceptor.data.RegexRule
import com.local.smsinterceptor.ui.theme.ErrorRed
import com.local.smsinterceptor.ui.theme.PrimaryPurple
import java.util.regex.Pattern
import com.local.smsinterceptor.parser.RegexGenerator

@Composable
fun RulesScreen(
    rules: List<RegexRule>,
    onAddRule: (RegexRule) -> Unit,
    onUpdateRule: (RegexRule) -> Unit,
    onDeleteRule: (RegexRule) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Parsing Rules",
                    style = MaterialTheme.typography.titleLarge,
                    color = PrimaryPurple,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Define regex patterns to extract details",
                    style = MaterialTheme.typography.labelMedium
                )
            }

            Button(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Rule")
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Rule", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (rules.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "No parsing rules defined.", style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(rules, key = { it.id }) { rule ->
                    RuleItem(
                        rule = rule,
                        onToggle = { active -> onUpdateRule(rule.copy(isActive = active)) },
                        onDelete = { onDeleteRule(rule) }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddRuleDialog(
            onDismiss = { showAddDialog = false },
            onSave = { rule ->
                onAddRule(rule)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun RuleItem(
    rule: RegexRule,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = rule.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Switch(
                        checked = rule.isActive,
                        onCheckedChange = onToggle
                    )

                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Rule",
                            tint = ErrorRed
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(8.dp)
            ) {
                Text(
                    text = "Triggers: ${rule.triggerWords}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            val typeText = if (rule.isBillRule) "Credit Card Bill" else "Standard Expense"
            Text(
                text = "Type: $typeText",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRuleDialog(
    onDismiss: () -> Unit,
    onSave: (RegexRule) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var triggerWords by remember { mutableStateOf("") }
    var isBillRule by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Custom Rule", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Rule Name") },
                    placeholder = { Text("e.g., Bank XYZ Debit") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = triggerWords,
                    onValueChange = { 
                        triggerWords = it
                        errorMessage = null 
                    },
                    label = { Text("Trigger Words (comma separated)") },
                    placeholder = { Text("e.g. spent, debited, paid") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Rule Type:", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(end = 8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = !isBillRule, onClick = { isBillRule = false })
                        Text("Expense", style = MaterialTheme.typography.bodyMedium)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = isBillRule, onClick = { isBillRule = true })
                        Text("Bill", style = MaterialTheme.typography.bodyMedium)
                    }
                }

                errorMessage?.let {
                    Text(text = it, color = ErrorRed, style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextButton(onClick = {
                    if (name.isBlank() || triggerWords.isBlank()) {
                        errorMessage = "Name and Trigger Words cannot be blank."
                        return@TextButton
                    }

                    val pattern = RegexGenerator.generatePattern(triggerWords, isBillRule)

                    onSave(
                        RegexRule(
                            name = name,
                            pattern = pattern,
                            amountGroup = RegexGenerator.getAmountGroup(isBillRule),
                            merchantGroup = RegexGenerator.getMerchantGroup(isBillRule),
                            dateGroup = RegexGenerator.getDateGroup(isBillRule),
                            isActive = true,
                            isBillRule = isBillRule,
                            triggerWords = triggerWords
                        )
                    )
                }) {
                    Text("Save", color = PrimaryPurple)
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}

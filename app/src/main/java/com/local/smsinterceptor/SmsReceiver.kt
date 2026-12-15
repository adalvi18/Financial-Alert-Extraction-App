package com.local.smsinterceptor

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Telephony
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import com.local.smsinterceptor.data.AppDatabase
import com.local.smsinterceptor.data.Bill
import com.local.smsinterceptor.data.Transaction
import com.local.smsinterceptor.parser.SmsParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SmsReceiver : BroadcastReceiver() {

    private val receiverScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            if (messages.isEmpty()) return

            val sender = messages[0].originatingAddress ?: "Unknown"
            val bodyBuilder = java.lang.StringBuilder()
            for (msg in messages) {
                bodyBuilder.append(msg.messageBody)
            }
            val body = bodyBuilder.toString()
            val timestamp = System.currentTimeMillis()

            val pendingResult = goAsync()

            receiverScope.launch {
                try {
                    val db = AppDatabase.getDatabase(context.applicationContext, this)
                    val activeRules = db.regexRuleDao().getActiveRules()
                    val parsed = SmsParser.parse(body, activeRules)

                    if (parsed != null && parsed.isBill) {
                        val bill = Bill(
                            cardName = parsed.merchant ?: sender,
                            amountDue = parsed.amount ?: 0.0,
                            dueDate = parsed.date ?: "",
                            body = body,
                            timestamp = timestamp
                        )
                        db.billDao().insertBill(bill)
                        showBillNotification(context, bill.cardName, bill.amountDue, bill.dueDate)
                    } else {
                        val transaction = if (parsed != null) {
                            Transaction(
                                sender = sender,
                                body = body,
                                merchant = parsed.merchant,
                                amount = parsed.amount,
                                date = parsed.date,
                                timestamp = timestamp,
                                isParsedSuccessfully = true
                            )
                        } else {
                            Transaction(
                                sender = sender,
                                body = body,
                                merchant = null,
                                amount = null,
                                date = null,
                                timestamp = timestamp,
                                isParsedSuccessfully = false
                            )
                        }

                        db.transactionDao().insertTransaction(transaction)

                        if (parsed != null) {
                            showNotification(context, parsed.merchant, parsed.amount)
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    private fun showNotification(context: Context, merchant: String?, amount: Double?) {
        val channelId = "transaction_alerts"
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Transaction Alerts",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Alerts when a transaction SMS is intercepted and parsed"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val displayMerchant = merchant ?: "Unknown Merchant"
        val displayAmount = amount?.let { "Rs. $it" } ?: "Unknown Amount"

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Transaction Intercepted")
            .setContentText("Spent at: $displayMerchant | Amt: $displayAmount")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ActivityCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
        }
    }
    private fun showBillNotification(context: Context, cardName: String, amount: Double, dueDate: String) {
        val channelId = "bill_alerts"
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Bill Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts for new credit card bills"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("New Bill Generated")
            .setContentText("$cardName: Rs. $amount due on $dueDate")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ActivityCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
        }
    }
}

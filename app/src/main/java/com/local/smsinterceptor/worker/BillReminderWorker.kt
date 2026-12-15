package com.local.smsinterceptor.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.local.smsinterceptor.data.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class BillReminderWorker(
    private val appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val db = AppDatabase.getDatabase(appContext, CoroutineScope(Job() + Dispatchers.IO))
            val unpaidBills = db.billDao().getUnpaidBillsSync()

            val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
            val today = Date()

            for (bill in unpaidBills) {
                // Extremely simple date parsing for alpha. Assumes dd-MM-yyyy or similar format.
                try {
                    val dateStr = bill.dueDate.replace("/", "-")
                    val parsedDate = sdf.parse(dateStr)
                    if (parsedDate != null) {
                        val diffInMillies = parsedDate.time - today.time
                        val diffInDays = TimeUnit.DAYS.convert(diffInMillies, TimeUnit.MILLISECONDS)

                        if (diffInDays in 0..3) {
                            showReminderNotification(appContext, bill.cardName, bill.amountDue, bill.dueDate, diffInDays.toInt())
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure()
        }
    }

    private fun showReminderNotification(context: Context, cardName: String, amount: Double, dueDate: String, daysLeft: Int) {
        val channelId = "bill_reminders"
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Bill Reminders",
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        val daysText = if (daysLeft == 0L.toInt()) "TODAY" else "in $daysLeft days"

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("Upcoming Bill Reminder")
            .setContentText("$cardName bill of Rs. $amount is due $daysText ($dueDate)")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        notificationManager.notify((System.currentTimeMillis() % 10000).toInt(), builder.build())
    }
}

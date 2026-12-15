# Financial Alert Extraction App

An Android app that reads bank and credit card SMS alerts and turns them into a clean list of transactions and upcoming bills — entirely on your phone.

The app has **no internet permission**. Messages are parsed locally and stored in an on-device database; nothing is ever sent anywhere.

## Features

- **Live SMS capture** — incoming bank alerts are parsed the moment they arrive, and you get a notification with the merchant and amount.
- **Historical sync** — one tap scans the last 6 months of your SMS inbox and imports past transactions and bills (duplicates are skipped).
- **Transactions dashboard** — total spent, a searchable list of transactions (by merchant, sender or message text), and a detail view showing the raw SMS next to what was extracted. Mis-parsed entries can be edited or deleted.
- **Credit card bill tracking** — statement alerts are recognised as bills, with amount due and due date. Bills can be marked as paid, and overdue bills are highlighted, with a filter for how long to keep showing them (7 days to 1 month).
- **Due-date reminders** — a daily background check sends a reminder when an unpaid bill is due within 3 days.
- **Custom parsing rules** — add your own rules using plain trigger words (e.g. `spent, debited, paid`); the app generates the regex for you. Rules can be toggled on/off or deleted.

## How parsing works

Each rule is a regex built from a list of trigger words by [`RegexGenerator`](app/src/main/java/com/local/smsinterceptor/parser/RegexGenerator.kt). When a message arrives, [`SmsParser`](app/src/main/java/com/local/smsinterceptor/parser/SmsParser.kt) tries the active rules in order and uses the first match to pull out:

| Rule type | Extracts |
|-----------|----------|
| Expense   | amount, merchant, date |
| Bill      | amount due, due date |

Supported currency markers: `Rs`, `Rs.`, `INR`, `USD`, `$`. Dates like `03-06-2026`, `03/06/2026` and `2026-06-03` are recognised.

The app ships with four default rules:

| Rule | Trigger words | Example message |
|------|---------------|-----------------|
| Debit/Spent Alert | spent, debited, charged, paid, transacted | `Your a/c ending 1234 has been debited by Rs. 500.00 at AMAZON on 03-06-2026.` |
| UPI Payment | sent, paid, to | `Paid Rs 250.00 to store@upi on 03-06-2026.` |
| Generic Bank Alert | txn, transaction, at | `Transaction of USD 45.50 at STARBUCKS-COFFEE on 03/06/2026.` |
| Credit Card Bill | statement, bill, generated, due | `Statement for card ending 1234 is generated. Total Due Rs 1200. Due Date: 16-06-2026.` |

Messages that don't match any rule are still saved and flagged as "Parsing Failed", so you can spot formats that need a new rule.

## Tech stack

- Kotlin, Jetpack Compose, Material 3
- Room (local SQLite database)
- WorkManager (daily bill reminders)
- Min SDK 26 (Android 8.0), target SDK 34

## Building and running

Requirements: Android Studio (or JDK 17 + Android SDK) and an Android phone with a SIM that receives bank SMS. An emulator works too, using its "send SMS" tool.

```bash
git clone https://github.com/adalvi18/Financial-Alert-Extraction-App.git
cd Financial-Alert-Extraction-App
./gradlew installDebug      # build and install on a connected device
```

Or open the folder in Android Studio and press **Run**.

On first launch, tap **Grant** to allow:

- `RECEIVE_SMS` / `READ_SMS` — to read bank alerts
- `POST_NOTIFICATIONS` (Android 13+) — for transaction and bill alerts

Run the unit tests with:

```bash
./gradlew test
```

## Project structure

```
app/src/main/java/com/local/smsinterceptor/
├── MainActivity.kt          # Navigation, permission prompts, schedules reminders
├── SmsReceiver.kt           # Handles incoming SMS and posts notifications
├── data/                    # Room entities and DAOs (Transaction, Bill, RegexRule)
├── parser/                  # SmsParser and RegexGenerator
├── ui/screens/              # Transactions, Bills and Rules screens
├── viewmodel/               # TransactionViewModel, historical SMS sync
├── worker/                  # BillReminderWorker (daily due-date check)
└── utils/                   # Date parsing helpers
```

## Known limitations & roadmap

| Limitation | Planned improvement |
|------------|---------------------|
| Amounts are displayed in rupees (`Rs.`) regardless of the currency in the message. | Capture the currency from the message and display it per transaction. |
| Bills are labelled with the SMS sender rather than the card name. | Extract the card name / last 4 digits from the statement text. |
| Rules are tried in order and the first match wins, so a broad rule can capture messages meant for a more specific one. | Add rule priorities, or score all matching rules and pick the most specific. |
| Transactions can't be exported from the app. | CSV export (the generation logic already exists in the ViewModel; it needs a share button). |

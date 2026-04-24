# Paytm UPI Sync Starter

Production-ready starter repo for an Android app plus Node.js backend that detects Paytm UPI payment notifications on-device, stores them in MongoDB, and syncs them to multiple logged-in devices in real time.

This starter is now biased toward Google Play review safety:
- SMS permissions are not used.
- Notification access is gated behind an in-app disclosure and explicit user opt-in.
- Raw financial notification text is not stored by default.
- A privacy policy and account-deletion flow are included.

## 1. High-Level Architecture Diagram

```text
                     +--------------------------------------+
                     |           Paytm Notification         |
                     |  "Rs 499 received from Rahul..."    |
                     +-------------------+------------------+
                                         |
                                         v
                        +----------------+----------------+
                        | Android Notification Listener   |
                        | - Filters Paytm notifications   |
                        | - Parses amount / txn ID        |
                        | - Builds transaction payload    |
                        +----------------+----------------+
                                         |
                             HTTPS + JWT | POST /api/transactions
                                         v
      +-------------------------------------------------------------------+
      |                        Node.js + Express API                       |
      | - JWT auth                                                        |
      | - Duplicate protection (fingerprint + unique indexes)             |
      | - Transaction persistence                                          |
      | - Daily/monthly summaries                                          |
      | - Socket.IO user rooms for multi-device sync                       |
      +---------------------------+-------------------+--------------------+
                                  |                   |
                                  v                   v
                         +--------+-------+   +-------+--------+
                         |    MongoDB     |   |   Socket.IO    |
                         | users          |   | transaction:new|
                         | transactions   |   | summary:update |
                         +--------+-------+   +-------+--------+
                                  ^                   |
                                  |                   |
                                  |           +-------+-------------------+
                                  |           | Other logged-in devices   |
                                  |           | - Dashboard auto-refresh  |
                                  |           | - Local notification      |
                                  |           +---------------------------+
                                  |
                         +--------+------------------+
                         | Android Dashboard App     |
                         | - Login / signup          |
                         | - RecyclerView list       |
                         | - Daily / monthly filter  |
                         | - Earnings summary        |
                         +---------------------------+
```

## 2. Step-by-Step Implementation Plan

1. Create the backend foundation with Express, MongoDB, JWT auth, and Socket.IO.
2. Model users and transactions with unique indexes to prevent duplicate payment ingestion.
3. Build auth APIs for signup and login and transaction APIs for create, list, and summary.
4. Emit per-user Socket.IO events whenever a new transaction is stored.
5. Build an Android app in Kotlin using MVVM, Retrofit, RecyclerView, and a notification listener.
6. Parse Paytm notification text into normalized transaction data before sending it to the backend.
7. Persist auth tokens locally, connect the socket with JWT, and refresh dashboard data on new events.
8. Show local notifications on receiving synced events from other devices.
9. Add daily/monthly filtering and total earnings summary on both backend and dashboard.
10. Run locally with MongoDB and two Android devices or emulators signed into the same account.

## 3. Project Structure

```text
paytm-upi-sync-starter/
├── backend/
│   ├── package.json
│   ├── .env.example
│   └── src/
│       ├── app.js
│       ├── server.js
│       ├── config/
│       ├── controllers/
│       ├── middleware/
│       ├── models/
│       ├── routes/
│       ├── services/
│       └── utils/
└── android/
    ├── build.gradle.kts
    ├── settings.gradle.kts
    ├── gradle.properties
    └── app/
        ├── build.gradle.kts
        └── src/main/
            ├── AndroidManifest.xml
            ├── java/com/example/paytmupisync/
            └── res/
```

## 4. Real-Time Sync Design

- Device A detects a Paytm notification and sends `POST /api/transactions` with JWT auth.
- Backend stores the transaction using a deterministic fingerprint and Mongo unique indexes.
- Backend emits `transaction:new` and `summary:update` to the Socket.IO room `user:<userId>`.
- Devices B and C connected with the same user token receive the event immediately.
- The app updates the list, refreshes totals, and shows a local notification.

Note: this starter uses Socket.IO for real-time sync. For guaranteed delivery when the app is fully backgrounded or killed, a production rollout should bridge the same backend events to Firebase Cloud Messaging.

## 5. Run Locally

### Backend

1. Open `backend/.env.example`, copy it to `.env`, and fill in MongoDB and JWT settings.
2. Install dependencies:
   ```bash
   cd backend
   npm install
   ```
3. Start the API:
   ```bash
   npm run dev
   ```
4. API base URL defaults to `http://10.0.2.2:4000/api` for Android emulators.

### Android

1. Open `android/` in Android Studio.
2. Set `BASE_URL` in `AppConfig.kt` if you are using a physical phone.
3. Sync Gradle and run the app on two devices.
4. Grant notification access to the app from Android settings.
5. Log in using the same account on both devices.
6. Generate a Paytm payment notification on one device and watch the second device sync in real time.

## 6. Play Store Safety Notes

- Do not add `READ_SMS`, `RECEIVE_SMS`, or Call Log permissions unless your app qualifies under Google Play's restricted-permission rules.
- Keep notification collection off until the user sees the disclosure screen and explicitly enables it.
- Publish a hosted privacy policy URL and keep the in-app privacy screen consistent with your Play Console Data safety answers.
- This app handles payment data, so you should expect to complete the Financial features declaration in Play Console.

## 7. Security Notes

- Passwords are hashed with `bcryptjs`.
- JWT is required for all transaction APIs and socket sessions.
- Duplicate transactions are rejected using `fingerprint` and optional `transactionId`.
- Raw notification payload is not stored by default. Set `STORE_RAW_MESSAGES=true` only for tightly controlled debugging.

## 8. API Overview

### Auth

- `POST /api/auth/signup`
- `POST /api/auth/login`
- `GET /api/auth/me`
- `DELETE /api/auth/account`

### Transactions

- `POST /api/transactions`
- `GET /api/transactions?range=daily`
- `GET /api/transactions?range=monthly`
- `GET /api/transactions/summary?range=monthly`

## 9. Android Detection Flow

- `PaytmNotificationListenerService` listens for posted notifications.
- `NotificationParser` extracts sender, amount, transaction ID, and timestamp from Paytm text.
- `DetectionRepository` posts normalized transactions to the backend.
- Dashboard sockets notify all other devices in the same account.

## 10. Publication Checklist

1. Host [PRIVACY_POLICY.md](C:/Users/Acer/Documents/Codex/2026-04-24/https-github-com-naveen02-s-upi-2/paytm-upi-sync-starter/PRIVACY_POLICY.md:1) on a public HTTPS URL.
2. Review [PLAY_STORE_READINESS.md](C:/Users/Acer/Documents/Codex/2026-04-24/https-github-com-naveen02-s-upi-2/paytm-upi-sync-starter/PLAY_STORE_READINESS.md:1) before uploading your bundle.
3. Ensure your Play Console Data safety answers match the actual app behavior.
4. Record a short reviewer video showing the disclosure screen and why notification access is essential to the app's core feature.
5. Do not claim Paytm affiliation unless you have written authorization.

## 11. Next Production Upgrades

- Add SMS fallback ingestion for banks/providers that do not expose rich notifications.
- Add FCM for guaranteed background delivery.
- Add admin audit tooling and role-based access.
- Add encrypted local cache with Room.


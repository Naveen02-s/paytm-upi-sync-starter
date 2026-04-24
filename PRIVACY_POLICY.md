# Privacy Policy

## Paytm UPI Sync

Paytm UPI Sync collects and processes limited account, notification-derived payment, and device-session data to help users detect incoming Paytm UPI payment notifications and sync those payment events across the user's signed-in devices.

### Data We Collect

- Account data: name, email address, encrypted password hash.
- Payment event data: sender name, amount, transaction identifier when present, payment timestamp, provider, and source.
- Notification-derived content: by default, the app does not store the full raw notification text on the backend. It is parsed on-device and only normalized payment fields are transmitted.
- Session data: authentication token and basic session metadata required to keep multiple devices signed in.

### How We Use Data

- To authenticate users.
- To store and display payment records.
- To sync new payment events in real time to the user's other signed-in devices.
- To generate daily and monthly totals.

### Data Sharing

- We do not sell personal or sensitive user data.
- We do not share payment data with third parties except infrastructure providers required to operate the service, such as your cloud host or database provider.

### Notification Access

The app requests Android notification access only to detect Paytm payment notifications for the app's core functionality. Notification access is disabled until the user explicitly accepts the in-app disclosure and chooses to enable the feature.

### Security

- Passwords are hashed.
- APIs require JWT authentication.
- Duplicate transaction protection is applied on the backend.
- Raw notification text is not stored by default.

### Data Retention

User data is retained until the user deletes the account or the developer removes inactive records according to the production retention policy.

### Account Deletion

Users can request deletion of their account and associated transaction data through the app's account deletion flow, which calls the backend deletion endpoint.

### Contact

Replace this section with your legal business name, support email, and mailing address before publishing.


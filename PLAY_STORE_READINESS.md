# Play Store Readiness Checklist

## Must Keep

- No SMS or Call Log permissions in the manifest.
- Clear in-app disclosure before users enable notification access.
- Public privacy policy URL that matches the app's actual behavior.
- Accurate Play Console Data safety answers.
- Account deletion path available to users.

## Review Notes

- Explain in your store listing that the app detects Paytm payment notifications on-device and syncs them to the same user's other devices.
- Do not imply you are Paytm unless you are officially affiliated.
- Prepare a tester account and a reviewer video demonstrating:
  - login
  - disclosure acceptance
  - notification access enablement
  - payment sync across devices

## Data Safety Likely Areas

- Personal info: email, name
- Financial info: payment history / transaction details
- App activity or in-app interactions: likely no, unless analytics are added
- Collected data is transmitted to your backend for core functionality

## Avoid Before Publishing

- Background collection without disclosure
- Storing full raw notification bodies unless truly required
- Any analytics or ads SDK added without updating disclosure and Data safety
- Claiming bank, wallet, or Paytm endorsement without permission

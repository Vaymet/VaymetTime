# VaymetTime error reports (Google Apps Script)

No VPS, rented server, or domain is needed. Google Apps Script receives reports and sends them using the Google account that deploys the script.

## 1. Create the private recipient setting

1. Open https://script.google.com/ while signed in to the Google account that should receive reports.
2. Create a new project and replace the editor contents with `Code.gs` from this folder.
3. Open **Project Settings** (gear) → **Script Properties** → **Add script property**.
4. Set the property name to `REPORT_RECIPIENT` and its value to the private destination email address.
5. Save. The destination address is deliberately not stored in this repository or Android APK.

## 2. Deploy the receiver

1. Click **Deploy** → **New deployment**.
2. Select type **Web app**.
3. Execute as **Me**.
4. Set access to **Anyone** so the Android app can submit reports without user sign-in.
5. Deploy and authorize the requested MailApp permission.
6. Copy the Web app URL ending in `/exec`.

Anyone with the URL can submit a report, so do not publish it in documentation. The receiver validates report length and applies a basic global burst limit. For a public app, monitor Apps Script quotas and consider additional abuse protection if traffic grows.

## 3. Connect the Android app

In `BugReportActivity.java`, replace `PASTE_GOOGLE_APPS_SCRIPT_WEB_APP_URL_HERE` with the deployed Web app URL. Commit that change to the feature branch and build/test the APK.

If you change the Apps Script later, deploy a new version using **Deploy → Manage deployments → Edit → New version**.

## Data sent

Only the user's written description, device manufacturer/model, Android version/SDK, and VaymetTime version are sent. No email address or account identifier is collected by this form.

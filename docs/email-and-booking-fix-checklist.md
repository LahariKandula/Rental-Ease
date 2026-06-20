# RentEase Email and Booking Fix Checklist

## What Codex Updated

- Added a notification-service email status endpoint:
  - `http://localhost:8086/notifications/email-status`
- Added clearer email error messages when Gmail SMTP fails.
- Moved Gmail password config to environment variables:
  - `GMAIL_USERNAME`
  - `GMAIL_APP_PASSWORD`
- Updated booking date display in React:
  - Backend stores the last occupied stay date.
  - Frontend now displays the real checkout date.
  - Example: start `2026-05-09`, 3 months -> checkout `2026-08-09`.
- Updated overlap messages:
  - If a property already has an accepted booking, the UI marks it booked and removes it from open rentals.

## What You Need To Do

### 1. Restart Updated Services

Restart these from Eclipse:

- `notification-service`
- `booking-service`
- `property-service`
- `gateway-service`
- React app

After restart, hard refresh browser with `Ctrl + F5`.

### 2. Fix Gmail Email Sending

You cannot view an old Gmail App Password after it is created. If you forgot it, create a new one.

Steps:

1. Open Google Account.
2. Enable 2-Step Verification.
3. Search for App Passwords.
4. Create a new app password for Mail.
5. Copy the 16 character password.
6. In Eclipse, open notification-service Run Configurations.
7. Add environment variables:
   - `GMAIL_USERNAME=yourgmail@gmail.com`
   - `GMAIL_APP_PASSWORD=your16characterapppassword`
   - `NOTIFICATION_EMAIL_ENABLED=true`
8. Restart notification-service.

Test:

- `http://localhost:8086/notifications/email-status`
- `http://localhost:8086/notifications/test-email/yourgmail@gmail.com`

### 3. Booking Overlap

Do not test with property `191`; it already has confirmed booking `28`.

Use an open rental like:

- Property `190`
- Property `189`
- Property `188`

If the app says a property is already booked, choose another open rental after refresh.

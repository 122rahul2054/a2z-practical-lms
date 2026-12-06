# A2Z Practical — One Full-Stack Project

This folder contains the React frontend and Spring Boot backend together.

## Requirements
- Node.js 18+
- Java 17+
- Maven 3.8+
- PostgreSQL

## 1. Database
Create the database:
```sql
CREATE DATABASE chemistry_lms;
```
Backend defaults are in `backend/src/main/resources/application.properties`. Set `DB_USERNAME` and `DB_PASSWORD` for your local PostgreSQL setup.

## 2. Configure payment
Edit `src/config.js`:
- `upiId`: your real UPI ID
- `upiName`: payee name
- `price`: course price in INR (currently ₹149)
- `qrImage`: `/payment-qr.png`

Create `public/payment-qr.png` and place your genuine UPI QR image there. Do not use a QR image with someone else's payment details.

## 3. Run backend
Terminal 1:
```bash
cd backend
mvn spring-boot:run
```
Backend: http://localhost:8080

On first run it creates four board courses and 149 placeholder practical records for each board. The default admin account is:
- Email: `admin@chemistryacademy.local`
- Password: `ChangeMe123!`

Change the admin credentials and JWT secret using environment variables before use:
- `ADMIN_EMAIL`
- `ADMIN_PASSWORD`
- `JWT_SECRET` (long random secret, at least 32 characters)
- `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`
- `FRONTEND_URL`

### Configure email OTP (required for student registration)
The backend uses SMTP. For Gmail, enable 2-Step Verification and create an **App Password** (do not use your normal Gmail password). Set these environment variables before starting Spring Boot:

Windows PowerShell example:
```powershell
$env:MAIL_HOST="smtp.gmail.com"
$env:MAIL_PORT="587"
$env:MAIL_USERNAME="your-academy-email@gmail.com"
$env:MAIL_PASSWORD="your-16-character-app-password"
mvn spring-boot:run
```

For other email providers, use their SMTP host, port and credentials. Never commit SMTP credentials to Git or share them with students. If SMTP is not configured correctly, student registration emails will not be delivered.

## 4. Run frontend
Terminal 2, from project root:
```bash
npm install
npm run dev
```
Open the Vite URL, usually http://localhost:5173. Vite proxies `/api` calls to Spring Boot.

## 5. Payment workflow
1. Student registers with name, email, optional mobile and password.
2. Backend emails a 6-digit OTP. The OTP expires after 5 minutes; resend is limited to once per 60 seconds and each OTP allows up to 5 attempts.
3. Student enters the OTP. Only a verified email can log in.
4. Student logs in and selects one of the four courses.
5. Website shows UPI QR, UPI ID and exact course price.
6. Student pays externally in their UPI app.
7. Student enters the UPI transaction/UTR reference and submits the built-in payment form.
8. Admin checks the bank/UPI statement independently and approves or rejects.
9. Approval creates the enrolment; student sees the approved course in their dashboard.

No Google Form is used.

## 6. API integration already included
- `POST /api/auth/register` — creates a pending account and sends OTP
- `POST /api/auth/verify-email` — verifies OTP and returns login token
- `POST /api/auth/resend-otp` — sends a replacement OTP
- `POST /api/auth/login` — rejects unverified accounts
- `GET /api/courses`
- `GET /api/me`
- `GET /api/me/enrollments`
- `POST /api/payments`
- `GET /api/payments/mine`
- `GET /api/admin/payments`
- `PATCH /api/admin/payments/{id}/review`

## Important before taking real payments
- This is an integrated starter project, not a production-audited payment platform.
- Admin must verify the actual transaction in the bank/UPI app. A student-entered reference ID is not proof of payment.
- Never ask students for UPI PIN, OTP, card PIN or banking password.
- For production, add HTTPS, rate limiting, email verification, password reset, stronger per-IP/email rate limiting, audit logs, secure token storage (prefer HttpOnly secure cookies), database backups and private storage for course files.
- Admin login is protected by the seeded ADMIN role. Change default credentials immediately.
- Replace the generated placeholder practical titles and experiment text with your real, board-checked Chemistry syllabus content before selling.
- Student account data is stored in PostgreSQL; do not expose the database publicly.
- UPI deep links may behave differently across browsers/devices. QR code and manually entering UPI ID remain available.

## Individual Google Meet classes (A2Z Practical update)

The admin dashboard now includes **Course-wise enrolled students** and **Schedule an individual Google Meet class**.

1. Approve a student's payment first. Only approved enrollments appear in the student/course selectors.
2. In the admin dashboard, choose the student, one of their purchased board courses, class title, date/time, and their Google Meet URL.
3. Select **Create class & email student**. The class is saved in the database and appears only in that student's LMS dashboard. The same details are emailed to the student's registered email address.
4. The admin can see all scheduled classes and use **Resend email** if the first email could not be sent.

### Gmail SMTP configuration

Email delivery requires SMTP credentials. For Gmail, enable 2-Step Verification on the sending Google account and create an **App Password**. Do not use your normal Gmail password. Configure these environment variables before starting the backend:

- `MAIL_HOST=smtp.gmail.com`
- `MAIL_PORT=587`
- `MAIL_USERNAME=your-sending-gmail-address`
- `MAIL_PASSWORD=your-16-character-google-app-password`

Keep the App Password private and do not commit it to source control. If SMTP is not configured, the class is still saved and displayed in the LMS, but the admin dashboard will show **Email not sent** and allow retry after configuration.

### API endpoints added

- `GET /api/admin/enrollments` — admin-only list of student/course enrollments.
- `GET /api/admin/live-classes` — admin-only list of scheduled classes.
- `POST /api/admin/live-classes` — admin-only create and email an individual class.
- `POST /api/admin/live-classes/{id}/resend-email` — admin-only resend notification.
- `GET /api/me/live-classes` — authenticated student's own classes only.

The student endpoint filters by the authenticated account email; students cannot request another student's classes through this endpoint. A student must already be enrolled in the selected course before an admin can schedule a class for them.

## Board/course-wise shared learning links

The admin dashboard now includes a **Share a link with all students of a course** section. Select a course (for example, CBSE Chemistry), choose a link type (Google Meet, YouTube, Zoom, Google Drive/PDF, or Other URL), enter a title and an `http`/`https` URL, and share it. The backend saves the link against that course and sends it to every currently enrolled student in that course by email. Students also see the resource in their dashboard after login.

The student endpoint (`GET /api/me/course-resources`) only returns resources for courses in that student's approved enrollments. Admin endpoints are `GET /api/admin/course-resources`, `POST /api/admin/course-resources`, and `DELETE /api/admin/course-resources/{id}`. The older one-student Google Meet scheduling feature remains available as an optional feature.

The SecurityConfig course practical matcher was also corrected from an invalid middle-`**` pattern to `/api/courses/*/practicals`.

# Miss Match Push Notification Service (Spring Boot)

Java 21 + Spring Boot REST API using Firebase Admin SDK to push notifications to FCM topics (such as `invite`, `all_users`, `en_flirt`) and individual device tokens.

## Prerequisites
1. Java 21 (installed).
2. Firebase service account JSON from **Firebase Console → Project Settings → Service accounts → Generate new private key** (for Firebase project `just-call-connect`).

Provide the credentials using either:
- **File**: Save it as `backend/notification-service/firebase-service-account.json` (or set `FIREBASE_SERVICE_ACCOUNT_PATH=/path/to/key.json`).
- **Environment variable** (recommended for Render/cloud): Set `FIREBASE_SERVICE_ACCOUNT_JSON` to the full JSON contents.

Optional API key protection:
- Set `NOTIFICATION_API_KEY=your-secret` and pass header `X-API-Key: your-secret` on `POST` requests.

## Run Locally
```powershell
cd backend\notification-service
.\gradlew.bat bootRun
```

## Run Tests
```powershell
cd backend\notification-service
.\gradlew.bat test
```

## API Endpoints

### Interactive Swagger UI
Open `http://localhost:8080/swagger-ui.html` after starting the server (`.\gradlew.bat bootRun`).

### 1. Health Check
`GET /health` or `GET /api/notifications/health`

### 2. Send Invite Push Notification (`invite` topic + `invite` Android channel)
`POST /api/notifications/invite`
```json
{
  "title": "New Call Invite",
  "body": "Someone in your community wants to talk!",
  "data": {
    "sender": "system"
  }
}
```
(Optionally specify `"topic": "hi_invite"` to target a language-specific invite topic; defaults to `"invite"`.)

### 3. Send Topic Notification (Flutter-compatible endpoint)
`POST /send-notification` or `POST /api/notifications/topic`
```json
{
  "topic": "en_flirt",
  "title": "Flirt Match Request",
  "body": "Someone is looking to connect!",
  "data": {
    "mode": "flirt"
  }
}
```

### 4. Send Direct Device Notification
`POST /api/notifications/token`
```json
{
  "token": "<device-fcm-token>",
  "title": "Incoming Call",
  "body": "Tap to answer",
  "channelId": "call_channel_id",
  "data": {
    "callId": "call_123",
    "callerId": "user_a",
    "receiverId": "user_b"
  }
}
```

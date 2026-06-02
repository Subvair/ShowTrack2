# Лаба 7: Firebase — Настройка проекта

## Шаг 1: Создание проекта Firebase

1. Перейди на https://console.firebase.google.com
2. "Create a new Firebase project" → введи имя проекта
3. Включи Google Analytics (нужно для Remote Config conditions)
4. В "Project Overview" нажми иконку Android
5. Package name: `com.example.showtrack`
6. Скачай `google-services.json` → помести в папку `app/`

## Шаг 2: Включить FCM (Cloud Messaging)

В консоли Firebase: Project Settings → Cloud Messaging → FCM API включён по умолчанию.

## Шаг 3: Remote Config

1. В консоли: Remote Config → Create Configuration
2. Добавь параметры:
   - `welcome_banner_text` (string) — "Добро пожаловать в ShowTrack!"
   - `is_top_week_enabled` (boolean) — false
   - `max_shows_per_page` (number) — 20
3. Нажми "Publish changes"

## Шаг 4: Cloud Firestore

1. Firestore Database → Create database → Standard Edition
2. Выбери регион (europe-north1 — минимальная задержка)
3. Start collection → название: `users`
4. Добавь тестовый документ с полями: name, email, fcmToken, updatedAt

## Шаг 5: Правила безопасности Firestore (Пункт 7)

В консоли: Firestore → Rules → вставь:

```
rules_version = '2';

service cloud.firestore {
  match /databases/{database}/documents {

    // Пользователь может читать и записывать только свой документ
    // request.auth.uid — UID из Firebase Authentication
    match /users/{userId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }

    // Запрет на чтение чужих документов → вернёт PERMISSION_DENIED
  }
}
```

## Шаг 6: Тестирование push (Пункт 4)

Получить OAuth 2.0 токен через Google OAuth Playground:
https://developers.google.com/oauthplayground
→ Scope: https://www.googleapis.com/auth/firebase.messaging

Отправить Data Message (работает в foreground И background):
```bash
curl -X POST \
  https://fcm.googleapis.com/v1/projects/YOUR_PROJECT_ID/messages:send \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "message": {
      "token": "DEVICE_FCM_TOKEN",
      "data": {
        "title": "Новый сериал",
        "body": "Breaking Bad добавлен в рекомендации",
        "screen": "movie_list"
      },
      "android": {
        "priority": "high"
      }
    }
  }'
```

Отправить комбинированное (notification + data):
```bash
curl -X POST \
  https://fcm.googleapis.com/v1/projects/YOUR_PROJECT_ID/messages:send \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "message": {
      "token": "DEVICE_FCM_TOKEN",
      "notification": {
        "title": "ShowTrack",
        "body": "Вышла новая серия Breaking Bad!"
      },
      "data": {
        "show_id": "169",
        "screen": "movie_detail"
      },
      "android": {
        "priority": "high",
        "notification": {
          "channel_id": "showtrack_push_channel"
        }
      }
    }
  }'
```

Ожидаемое поведение:
- Foreground → onMessageReceived() → уведомление в шторке
- Background (Data Message) → onMessageReceived() → уведомление в шторке
- Background (Notification Message) → система показывает автоматически
- Нажатие → открывает MainActivity с данными из data-блока в Intent

# JARVIS AI — сборка APK через GitHub

## Как собрать APK с телефона

1. Создай новый репозиторий на GitHub.
2. Загрузи **содержимое папки `JarvisAndroidTermux`** в корень репозитория (файлы `settings.gradle`, `build.gradle`, `app/` и папку `.github/`).
3. Открой вкладку **Actions** и разреши запуск GitHub Actions, если GitHub попросит.
4. Запусти workflow **Build JARVIS AI APK and publish to Pages** кнопкой **Run workflow**, либо сделай commit/push в ветку `main` или `master`.
5. Дождись зелёной отметки успешного выполнения.

## Где скачать APK

- **Actions → последний запуск → Artifacts → JarvisAI-debug-apk** — скачать ZIP с APK.
- Для страницы скачивания открой **Settings → Pages** и установи **Build and deployment → Source: GitHub Actions**. После успешного запуска адрес Pages появится в результате workflow `Deploy to GitHub Pages`. На странице будет кнопка скачивания `JarvisAI-debug.apk`.

## Важно

- Это debug APK для тестирования, не подписанный релиз для публикации в Google Play.
- GitHub Actions собирает APK; GitHub Pages только размещает страницу и APK.
- В текущем приложении онлайн-режим — это открытие обычного поиска, а не подключённый полноценный ИИ/API.
- Не добавляй секретные API-ключи в исходный код или APK.


### Исправление ошибки Android SDK `Failed to find package tools`

В workflow используется `android-actions/setup-android@v4`. Версия v3 могла запрашивать устаревший пакет `tools`, который Google больше не публикует. Не добавляй `tools` в список пакетов SDK.

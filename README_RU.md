# JARVIS AI — стартовый Android-проект для сборки в Termux

Это стартовый прототип: интерфейс, русская озвучка Android TTS, голосовой ввод через системный распознаватель, базовые офлайн-команды и онлайн-поиск. Это **ещё не полноценная локальная языковая модель и не подключённый облачный ИИ**.

## 1. Подготовь Termux

Рекомендуется актуальный Termux. Открой Termux и выполни:

```bash
pkg update && pkg upgrade -y
pkg install -y git openjdk-21 gradle android-sdk aapt2 apksigner zipalign
termux-setup-storage
```

Если `android-sdk` недоступен в твоём репозитории Termux, сначала проверь обновление Termux и репозитории через `termux-change-repo`.

## 2. Распакуй проект

Скопируй ZIP в папку Download, затем:

```bash
mkdir -p ~/JarvisAI
cd ~/JarvisAI
unzip ~/storage/downloads/JarvisAndroidTermux.zip
```

Если архив распаковался во вложенную папку, перейди в неё — там должны быть `settings.gradle`, `build.gradle` и папка `app`.

## 3. Настрой Android SDK

Проверь, где установлен SDK:

```bash
echo $ANDROID_HOME
ls $PREFIX/opt/android-sdk
```

Если SDK находится в `$PREFIX/opt/android-sdk`, выполни:

```bash
export ANDROID_HOME="$PREFIX/opt/android-sdk"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
```

Если Gradle не видит SDK, создай `local.properties` в корне проекта:

```bash
echo "sdk.dir=$PREFIX/opt/android-sdk" > local.properties
```

Путь к ARM64 `aapt2` может различаться. Проверь:

```bash
which aapt2
```

Открой `gradle.properties` и замени значение `android.aapt2FromMavenOverride` на путь, который вывела команда `which aapt2`. Если `aapt2` лежит не в PATH, найди его в `$ANDROID_HOME/build-tools/`.

Убедись, что установлена платформа Android 35. Если она отсутствует, установи её через SDK Manager, доступный в твоём SDK.

## 4. Собери APK

В корне проекта:

```bash
gradle --no-daemon assembleDebug
```

Готовый APK должен появиться здесь:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Скопировать его в папку загрузок:

```bash
cp app/build/outputs/apk/debug/app-debug.apk ~/storage/downloads/JarvisAI-debug.apk
```

Открой файл из «Загрузок» и разреши установку приложения из выбранного источника, если Android попросит.

## Что уже работает

- Интерфейс Jarvis.
- Переключение демонстрационного онлайн/офлайн режима.
- Голосовой ввод на русском через системный сервис Android.
- Русская озвучка ответов через Android TextToSpeech.
- Базовые локальные команды: приветствие, помощь, время.
- Онлайн-поиск через приложение браузера/поиска.

## Что ещё нужно разработать

- Реальный офлайн-ИИ: интеграция компактной локальной модели, совместимой с памятью и производительностью телефона.
- Реальный онлайн-ИИ: подключение к выбранному API через защищённый сервер. Не вставляй секретный API-ключ прямо в APK.
- Полноценные игровые профили и разрешённые Android способы взаимодействия с играми. Android не позволяет универсально управлять любым приложением в обход его ограничений.

Если сборка завершится ошибкой, пришли последние 30–50 строк вывода Termux — по ним можно определить, чего не хватает.

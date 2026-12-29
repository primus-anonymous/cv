[Русский](#резюме) | [English](#cv)

---

# Резюме

Интерактивное Android-приложение — резюме мобильного разработчика, данные для которого загружаются в реальном времени из **Firebase Realtime Database**. Контент можно обновлять «на лету» прямо через консоль Firebase без выпуска новой версии приложения.

Реализована аналитика (**Firebase Analytics**) для отслеживания взаимодействия потенциального работодателя с разделами резюме — какие проекты, контакты и ссылки вызывают наибольший интерес.

- **Версия:** `2.2.0` (`versionCode 14`)
- **Google Play:** https://play.google.com/store/apps/details?id=com.neocaptainnemo.cv
- **Шаблон структуры базы данных:** [data.json](https://github.com/primus-anonymous/cv/blob/master/data.json)

## Возможности

- **Загрузка данных и офлайн-кэш** — однократные запросы к Firebase Realtime Database (`get().await()`) с включённой локальной офлайн-персистентностью.
- **Локализация (`ru` / `en`)** — автоматическое определение языка устройства с резервным переключением на английский при отсутствии перевода.
- **Контакты** — профиль разработчика и быстрые действия для звонка, Telegram, отправки email, перехода на GitHub и открытия PDF-версии резюме.
- **Проекты** — адаптивная сетка проектов с фильтрацией по платформам (**Все / Android / iOS**) и детальным экраном (описание с поддержкой HTML, обязанности, стек технологий, ссылка на исходный код, кнопка перехода в магазин и кнопка «Поделиться»).
- **Общее** — секции с общей информацией, опытом работы, образованием и технологиями (поддержка HTML-разметки).
- **Современный интерфейс** — Material 3 со светлой и тёмной темой и поддержкой edge-to-edge.
- **Аналитика событий** — логирование переходов по вкладкам, просмотров проектов и нажатий на контакты/ссылки.

## Технологический стек

- **Язык:** Kotlin 2.4
- **UI:** Jetpack Compose, Material 3, edge-to-edge, Coil 3 (загрузка изображений)
- **Навигация:** Type-safe Navigation Compose (`kotlinx.serialization`)
- **Архитектура и асинхронность:** MVVM / UDF (`StateFlow`), Kotlin Coroutines (`suspend` + `kotlinx-coroutines-play-services`)
- **DI:** Hilt + KSP
- **Бэкенд и аналитика:** Firebase Realtime Database, Firebase Analytics (через Firebase BoM)
- **Сборка и качество кода:** Gradle 9 (Kotlin DSL + Version Catalog `gradle/libs.versions.toml`), AGP 9, ktlint, Android Lint, GitHub Actions CI
- **Тестирование:** Kotest (JUnit 5), MockK, Turbine, `kotlinx-coroutines-test`, Compose UI Testing

## Структура проекта

- `:app` — слой представления (Jetpack Compose экраны, `ViewModel` с иммутабельными `UiState`, типобезопасная навигация, утилиты для `Intent`, unit- и UI-тесты).
- `:core` — доменный и data-слой (`CvRepository` для Firebase Realtime Database, `AnalyticsService`, `LocaleService`, модели данных, Hilt-модуль `CoreModule`, consumer-правила R8, unit-тесты).

## Настройка и запуск

### Требования
- Android Studio Panda (2025.3.4+) или совместимая версия с JDK 17 / 21
- Android SDK 37.1 (`minSdk 24`, `targetSdk 37`)

### Настройка Firebase
1. Создайте проект в [Firebase Console](https://console.firebase.google.com/) и добавьте Android-приложение с `applicationId = com.neocaptainnemo.cv` (или измените его в `app/build.gradle.kts`).
2. Скачайте файл `google-services.json` и поместите его в `app/google-services.json`.
3. Включите **Realtime Database** и импортируйте структуру данных по образцу [data.json](https://github.com/primus-anonymous/cv/blob/master/data.json). Для мультиязычности используйте ключи (`*_key`) и узел `resources` с локалями `en` / `ru`.

### Полезные команды

```bash
# Сборка debug и release APK
./gradlew assembleDebug
./gradlew assembleRelease

# Запуск unit-тестов (:app и :core)
./gradlew testDebugUnitTest

# Запуск Compose UI тестов на подключённом устройстве / эмуляторе
./gradlew connectedDebugAndroidTest

# Проверка и автоформатирование кода (ktlint) и Android Lint
./gradlew ktlintCheck
./gradlew ktlintFormat
./gradlew lintDebug
```

## История изменений

### 2.2.0
- Обновлён стек сборки и зависимостей: Gradle 9.4, AGP 9.2, Kotlin 2.4, KSP, Hilt 2.61, Compose BOM, Coil 3, Firebase BoM, Version Catalog (`libs.versions.toml`).
- Переход на однократную загрузку данных из Firebase (`get().await()`), добавлены состояния ошибок с кнопкой повтора и центрированный `CircularProgressIndicator`.
- Типобезопасная навигация Compose, edge-to-edge, обновлённый Material 3 UI и безопасная обработка `Intent`.
- Расширено покрытие unit- и Compose UI тестами (72 теста), настроен Android CI в GitHub Actions и Dependabot.

---

# CV

Interactive Android CV app for a mobile software developer powered by **Firebase Realtime Database**. Content can be updated on the fly via the Firebase Console without shipping a new app release.

**Firebase Analytics** is integrated to track recruiter and employer interactions across tabs, projects, and contact actions to understand which sections get the most attention.

- **Version:** `2.2.0` (`versionCode 14`)
- **Google Play:** https://play.google.com/store/apps/details?id=com.neocaptainnemo.cv
- **Firebase database template:** [data.json](https://github.com/primus-anonymous/cv/blob/master/data.json)

## Features

- **On-demand fetch & offline cache** — one-shot reads from Firebase Realtime Database (`get().await()`) with local offline persistence enabled.
- **Localization (`en` / `ru`)** — automatic device locale detection with English fallback when a localized key is missing.
- **Contacts** — developer header and one-tap actions for phone call, Telegram, email, GitHub profile, and PDF CV.
- **Projects** — adaptive grid with platform filtering (**All / Android / iOS**) and a rich project details screen (HTML-formatted description, duties, tech stack, source code link, store FAB, and share action).
- **Common** — card-based sections for summary, tech stack, work experience, education, and languages with HTML formatting support.
- **Modern UI** — Material 3 with light/dark themes and edge-to-edge rendering.
- **Analytics** — logs tab switches, project views, shares, and contact/link clicks.

## Tech Stack

- **Language:** Kotlin 2.4
- **UI:** Jetpack Compose, Material 3, edge-to-edge, Coil 3 (image loading)
- **Navigation:** Type-safe Navigation Compose (`kotlinx.serialization`)
- **Architecture & Async:** MVVM / UDF (`StateFlow`), Kotlin Coroutines (`suspend` + `kotlinx-coroutines-play-services`)
- **DI:** Hilt + KSP
- **Backend & Analytics:** Firebase Realtime Database, Firebase Analytics (via Firebase BoM)
- **Build & Quality:** Gradle 9 (Kotlin DSL + Version Catalog `gradle/libs.versions.toml`), AGP 9, ktlint, Android Lint, GitHub Actions CI
- **Testing:** Kotest (JUnit 5), MockK, Turbine, `kotlinx-coroutines-test`, Compose UI Testing

## Project Structure

- `:app` — presentation layer (Jetpack Compose screens, ViewModels exposing immutable `UiState`, type-safe navigation routes, safe `Intent` helpers, unit & Compose UI tests).
- `:core` — data & service layer (`CvRepository` backed by Firebase Realtime Database, `AnalyticsService`, `LocaleService`, data models, Hilt `CoreModule`, R8 consumer rules, unit tests).

## Setup & Running

### Prerequisites
- Android Studio Panda (2025.3.4+) or compatible version with JDK 17 / 21
- Android SDK 37.1 (`minSdk 24`, `targetSdk 37`)

### Firebase Configuration
1. Create a project in the [Firebase Console](https://console.firebase.google.com/) and register an Android app with `applicationId = com.neocaptainnemo.cv` (or update it in `app/build.gradle.kts`).
2. Download `google-services.json` and place it at `app/google-services.json`.
3. Enable **Realtime Database** and seed it using [data.json](https://github.com/primus-anonymous/cv/blob/master/data.json) as a reference. For multi-language content, store resource keys (`*_key`) alongside a `resources` map for `en` / `ru`.

### Useful Commands

```bash
# Build debug and release APKs
./gradlew assembleDebug
./gradlew assembleRelease

# Run unit tests (:app and :core)
./gradlew testDebugUnitTest

# Run Compose UI instrumented tests on a connected device / emulator
./gradlew connectedDebugAndroidTest

# Code style (ktlint) and Android Lint
./gradlew ktlintCheck
./gradlew ktlintFormat
./gradlew lintDebug
```

## Changelog

### 2.2.0
- Modernized build & dependencies: Gradle 9.4, AGP 9.2, Kotlin 2.4, KSP, Hilt 2.61, Compose BOM, Coil 3, Firebase BoM, and Version Catalog (`libs.versions.toml`).
- Switched to one-shot Firebase fetching (`get().await()`), added localized error states with Retry, and centered `CircularProgressIndicator` loading states.
- Added type-safe Navigation Compose, edge-to-edge layout, Material 3 UI polish, and safe `Intent` handling.
- Expanded unit and Compose UI test coverage (72 tests) and configured GitHub Actions Android CI & Dependabot.

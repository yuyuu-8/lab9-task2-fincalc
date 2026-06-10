# Задание 2. Финансовый калькулятор (Compose Multiplatform)

Кроссплатформенный калькулятор сложного процента. Вариант **8**. Единый код на
Kotlin Multiplatform + Compose Multiplatform для Android, Desktop, Web (iOS — настроен).

## Возможности

- **Поля ввода:** начальная сумма, годовая ставка (%), срок (лет), капитализация (ежемесячно / ежеквартально / ежегодно).
- **Расчёт:** итоговая сумма и прибыль по формуле сложного процента `A = P·(1 + r/n)^(n·t)`.
- **График роста капитала** на Compose **Canvas** с анимацией отрисовки (на Android — градиентная заливка, на iOS — более тонкая линия).
- **Сохранение истории** расчётов (multiplatform-settings), просмотр и очистка.
- **Локализация ru / en / be** с переключением прямо в интерфейсе (CompositionLocal).
- **Валидация ввода** + обработка исключений с выводом в консоль.
- **Платформенные стили:** Android/Web — `Slider`; iOS/Desktop — пошаговый ввод (`−`/`+`); карточка результата с тенью (Android) или рамкой (Desktop).

## Технологии

- Kotlin Multiplatform + Compose Multiplatform.
- Математика на Kotlin (`FinanceCalculator`), `Canvas` для графика.
- **kotlinx.serialization** + **multiplatform-settings** — история расчётов.
- Состояние через `ViewModel` + `StateFlow` (вычисления синхронные, без сети).

## Структура

Основной код — в `shared/src/commonMain/kotlin/by/stepuk/fincalc/`:
`calc/` (логика и модели), `data/` (история), `i18n/` (локализация), `presentation/` (ViewModel), `ui/` (экран и график).

## Сборка и запуск

> Путь к проекту не должен содержать кириллицу (ограничение Android Gradle Plugin на Windows).

```bash
./gradlew :desktopApp:run                       # Desktop — проще всего
./gradlew :webApp:wasmJsBrowserDevelopmentRun   # Web
./gradlew :androidApp:assembleDebug             # Android (или конфигурация androidApp в IDE)
```

## Тесты

```bash
./gradlew :shared:jvmTest
```

- **Модульные** (`commonTest/FinanceCalculatorTest.kt`) — расчёты (месячная/квартальная/годовая капитализация), валидация, форматирование.
- **Интеграционные** (`commonTest/HistoryAndViewModelTest.kt`) — сохранение/загрузка истории (MapSettings), сценарий ViewModel «расчёт → сохранение».
- **UI / виджеты** (`jvmTest/CalculatorScreenUiTest.kt`) — отрисовка, кнопка «Рассчитать», ошибка валидации, переключение языка.

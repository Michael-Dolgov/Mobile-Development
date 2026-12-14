# Лабораторная 5. Intent и переходы между Activity

Источник — `LAB_Android_v2.doc`, задания 5.1–5.3.

## Краткая теория

Явный `Intent` называет класс экрана. Неявный описывает действие и при необходимости передаёт URI. Android ищет подходящий обработчик по действию, категориям и данным. Фильтр `MAIN` + `LAUNCHER` определяет экран, который открывается по иконке приложения. Если вызывающему экрану нужен ответ, он регистрирует `ActivityResultContract`, запускает экран через launcher и разбирает код результата и данные.

## Чеклист

### 5.1. Две Activity и явный переход

- [x] В отдельном учебном проекте `lab5_1` созданы две Java Activity со своими разметками. Обе зарегистрированы в манифесте. У первой кнопка вызывает `startActivity(new Intent(MainActivity.this, SecondActivity.class))`, у второй кнопка возврата вызывает `finish()`.
- [x] Показать тот же механизм в 2048. `StartMenuActivity` открывает `MainActivity` по кнопке «Начать игру». Экраны используют разные XML и объявлены в манифесте. [Обработчик](../app/src/main/java/com/example/game2048/StartMenuActivity.kt#L20) · [Манифест](../app/src/main/AndroidManifest.xml#L22)

### 5.2. MetroPicker и результат выбора

- [x] В отдельном учебном проекте `lab5_2` создан MetroPicker. Вспомогательная `ListViewActivity` показывает станции метро через `ArrayAdapter`. В главной форме есть кнопка выбора и поля состояния с ID.
- [x] Кнопка запускает список явным Intent через `ActivityResultLauncher`. При выборе станция передаётся в `Intent` через `putExtra`, дочерняя Activity вызывает `setResult(RESULT_OK, result)` и `finish()`.
- [x] Callback главной Activity читает extra и обновляет `TextView`. Кнопка «Отмена» и системный «Назад» обрабатываются как отмена: приложение показывает сообщение и сохраняет предыдущий выбор.
- [ ] Повторить ручную проверку MetroPicker на устройстве. Сценарий из задания — выбрать станцию, выбрать другую и затем отменить выбор. Здесь сверены обе ветки исходников отдельного проекта.

В 2048 похожий сценарий возврата выбора используется при редактировании записи истории. Диалог передаёт максимальную плитку в `Bundle` через Fragment Result API, а история принимает её и обновляет запись. [Отправитель](../app/src/main/java/com/example/game2048/ui/GameResultDialog.kt#L31) · [Получатель](../app/src/main/java/com/example/game2048/ui/StatsDialog.kt#L87)

```kotlin
val result = Bundle(args).apply { putInt(TILE, tiles[selected]) }
parentFragmentManager.setFragmentResult(REQUEST, result)
```

### 5.3. Навигация в 2048

- [x] Спроектировать 3–4 Activity. В проекте три: `StartMenuActivity`, `MainActivity` и `RulesActivity`. [Регистрация](../app/src/main/AndroidManifest.xml#L22)
- [x] Использовать явный Intent. Стартовый экран открывает игру, а пункт игрового меню — правила. [Переход к игре](../app/src/main/java/com/example/game2048/StartMenuActivity.kt#L20) · [Переход к правилам](../app/src/main/java/com/example/game2048/MainActivity.kt#L58)
- [x] Использовать неявный Intent. «Что такое 2048?» передаёт HTTPS-ссылку через `ACTION_VIEW`. Если обработчика нет, появляется Toast. [Открытие ссылки](../app/src/main/java/com/example/game2048/StartMenuActivity.kt#L23)

## Как это видно в коде

```kotlin
// «Начать игру».
startActivity(Intent(this, MainActivity::class.java))

// «Что такое 2048?» внутри блока try.
val article = Uri.parse(getString(R.string.about_game_url))
startActivity(Intent(Intent.ACTION_VIEW, article))
```

Первая строка задаёт конкретный класс. Во втором случае Android подбирает приложение, способное открыть ссылку. [Оба обработчика](../app/src/main/java/com/example/game2048/StartMenuActivity.kt#L20)

**Демонстрация.** На старте открыть статью, вернуться в игру, нажать «Начать игру», затем открыть «Правила игры» и вернуться системной кнопкой «Назад».

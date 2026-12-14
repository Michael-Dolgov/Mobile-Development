# Лабораторная 7. Хранение данных в SQLite

Источник — `LAB_Android_v2.doc`, теория хранения данных, пример 7.1 и задание 7.1.

## Краткая теория

Настройки «ключ — значение» подходят для отдельных параметров, файлы — для содержимого целиком, SQLite — для структурированных записей и выборок. `SQLiteOpenHelper` открывает базу приложения, вызывает `onCreate()` при первом создании и `onUpgrade()` при переходе на новую версию. `query()` возвращает `Cursor`. Чтобы прочитать его вручную, нужно перейти на строку и получить поля через типизированные методы `getLong()`, `getInt()` и другие. `ContentValues` связывает имена колонок со значениями при записи. После изменения истории UI получает свежий курсор.

## Чеклист задания 7.1

- [x] Добавить базу в приложение. Приватная `game_history.db` содержит `game_results` с датой и максимальной плиткой и `game_records` с лучшим счётом. Номер партии в списке берётся из `_id`. [Схема](../app/src/main/java/com/example/game2048/history/db/GameHistoryDbHelper.kt#L17)
- [x] Создавать и обновлять схему. `onCreate()` создаёт историю и добавляет демонстрационные записи. Миграция на версию 2 сохраняет старые записи и добавляет таблицу рекордов и уникальный индекс `game_id`. [Создание и миграция](../app/src/main/java/com/example/game2048/history/db/GameHistoryDbHelper.kt#L35)
- [x] Вставлять результаты. `GameViewModel` ставит завершённую партию в очередь, а `finishGame()` записывает результат и обновляет рекорд в транзакции. Повторное сохранение того же `game_id` сохраняет одну запись. [Сохранение из модели](../app/src/main/java/com/example/game2048/game/GameViewModel.kt#L62) · [Транзакция](../app/src/main/java/com/example/game2048/history/db/GameHistoryDbHelper.kt#L76)
- [x] Читать историю и отдельную запись. `queryHistory()` возвращает курсор в порядке от свежих к старым, `findById()` читает одну запись и закрывает свой курсор через `use`. [Чтение](../app/src/main/java/com/example/game2048/history/db/GameHistoryDbHelper.kt#L92) · [Преобразование строки](../app/src/main/java/com/example/game2048/history/db/GameResultMapper.kt)
- [x] Обновлять и удалять результаты по ID. `updateResult()` использует `ContentValues`, а обе операции передают значения для условия `_id = ?` отдельными аргументами. [Операции записи](../app/src/main/java/com/example/game2048/history/db/GameHistoryDbHelper.kt#L110)
- [x] Повторить запрос после записи и обновить список. Репозиторий предоставляет операции хранения, а диалог выполняет их в рабочем потоке и передаёт новый курсор адаптеру в главном потоке. [Репозиторий](../app/src/main/java/com/example/game2048/history/GameHistoryRepository.kt) · [Обновление UI](../app/src/main/java/com/example/game2048/ui/StatsDialog.kt#L46)

## Как это видно в коде

```kotlin
override fun deleteById(id: Long): Boolean =
    writableDatabase.delete(NAME, "$ID = ?", arrayOf(id.toString())) == 1
```

`NAME` — это `game_results`, а `ID` — `_id`. SQLite получает ID как аргумент для `?`. Если удалена одна строка, метод возвращает `true`, и диалог показывает историю по свежему запросу. [Удаление в БД](../app/src/main/java/com/example/game2048/history/db/GameHistoryDbHelper.kt#L116) · [Обработка удаления](../app/src/main/java/com/example/game2048/ui/StatsDialog.kt#L87)

**Демонстрация.** Открыть «Статистика», выбрать одну из начальных записей и изменить максимальную плитку. Долгим нажатием удалить запись и повторно открыть историю. Завершить партию, чтобы появилась новая запись. Проверить содержимое `game_history.db` можно через App Inspection → Database Inspector с запущенным debug-приложением на устройстве с API 26 или выше.

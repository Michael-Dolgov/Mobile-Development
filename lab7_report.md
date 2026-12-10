# Лабораторная работа № 7А. История игр в SQLite

**Задание 7.1.** В приложении 2048 можно добавлять, читать, изменять и удалять результаты через окно «Статистика». Результаты вводятся вручную. После каждого изменения список обновляется.

## Где находится база

SQLite хранит таблицы в локальном файле. При первом открытии статистики `SQLiteOpenHelper` создаёт `game_history.db` в приватном каталоге приложения на устройстве. Точный путь возвращает `context.getDatabasePath("game_history.db")`. При создании базы добавляются три примера. После удаления они не появляются заново при открытии списка.

В таблице `game_results` одна строка соответствует одной партии. Поле `_id` хранит уникальный номер, `finished_at` — время в миллисекундах с начала эпохи Unix, `max_tile` — максимальную плитку.

## Что открыть в коде

1. [GameHistoryDbHelper.kt](app/src/main/java/com/example/game2048/history/db/GameHistoryDbHelper.kt) содержит схему таблицы, `onCreate()` и все запросы. Для чтения используется `readableDatabase`, для записи — `writableDatabase`. Версия схемы 1. При её повышении в `onUpgrade()` потребуется описать миграцию.
2. [GameHistoryRepository.kt](app/src/main/java/com/example/game2048/history/GameHistoryRepository.kt) предоставляет общий экземпляр через `GameHistoryRepository.get(context)`. Ключевое слово `by` передаёт вызовы методов помощнику SQLite.
3. [GameResultMapper.kt](app/src/main/java/com/example/game2048/history/db/GameResultMapper.kt) собирает пары «столбец — значение» в `ContentValues` для записи и преобразует текущую строку `Cursor` в объект `GameResult`.
4. [StatsDialog.kt](app/src/main/java/com/example/game2048/ui/StatsDialog.kt) выполняет запросы в фоновом потоке. [GameHistoryAdapter.kt](app/src/main/java/com/example/game2048/ui/GameHistoryAdapter.kt) показывает строки курсора в `ListView`. Метод `changeCursor()` заменяет курсор и закрывает предыдущий.

## Как показать CRUD на защите

| Действие в «Статистике» | Метод | SQL |
|---|---|---|
| «Добавить результат» → выбрать 256 → «Сохранить» | `insertResult()` | INSERT |
| Найти новую игру по номеру в начале списка | `queryHistory()` | SELECT |
| Нажать на неё и изменить плитку на 512 | `updateResult()` | UPDATE |
| Удерживать эту же строку и подтвердить удаление | `deleteById()` | DELETE |

Номер и дата при редактировании сохраняются. Условие `_id = ?` с отдельным аргументом ограничивает изменение или удаление выбранной строкой.

## Как увидеть таблицу

На устройстве или эмуляторе с Android 8.0 и выше запусти отладочную сборку и открой «Статистику». В Android Studio выбери **View → Tool Windows → App Inspection → Database Inspector**, процесс `com.example.game2048`, затем `game_history.db → game_results`. В [Database Inspector](https://developer.android.com/studio/inspect/database) можно выполнить запрос вручную.

```sql
SELECT _id, datetime(finished_at / 1000, 'unixepoch', 'localtime') AS played_at, max_tile
FROM game_results
ORDER BY finished_at DESC, _id DESC;
```

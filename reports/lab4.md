# Лабораторная 4. Списки и адаптеры

Источник — `LAB_Android_v2.doc`, разделы 4А.1–4А.3, задание 4.1.

## Краткая теория

`ListView` запрашивает у адаптера представления строк. `ArrayAdapter` подходит для данных в памяти, `SimpleAdapter` сопоставляет ключи набора данных с полями строки, а `CursorAdapter` читает результат запроса к БД. Курсору нужна колонка `_id`. `newView()` создаёт строку из XML, `bindView()` подставляет данные в созданную или переиспользованную строку. `Context` предоставляет адаптеру ресурсы и тему для построения строки и форматирования текста.

## Чеклист задания 4.1

- [x] Создать собственную разметку элемента списка. Учебный пример выводит список на `ArrayAdapter`. В истории 2048 оформлением строки управляет `item_result.xml` с тремя полями: номер партии, дата, максимальная плитка. [Разметка строки](../app/src/main/res/layout/item_result.xml)
- [x] Добавить адаптер в раздел статистики. `StatsDialog` подключает `GameHistoryAdapter` к `ListView`. [Разметка списка](../app/src/main/res/layout/dialog_game_history.xml) · [Подключение адаптера](../app/src/main/java/com/example/game2048/ui/StatsDialog.kt#L33)
- [x] Связать данные и представление. `GameResultMapper` читает текущую строку в `GameResult`, адаптер форматирует дату и заполняет поля. `changeCursor()` подменяет набор данных и закрывает предыдущий курсор. [Модель](../app/src/main/java/com/example/game2048/history/GameResult.kt) · [Маппер](../app/src/main/java/com/example/game2048/history/db/GameResultMapper.kt) · [Адаптер](../app/src/main/java/com/example/game2048/ui/GameHistoryAdapter.kt)

## Как это видно в коде

```text
SELECT → Cursor → GameResultMapper → GameHistoryAdapter → item_result → ListView
```

```kotlin
override fun newView(context: Context, cursor: Cursor, parent: ViewGroup): View =
    LayoutInflater.from(context).inflate(R.layout.item_result, parent, false)
        .apply { tag = Cells(this) }
```

`Cells` хранит ссылки на поля строки. При повторном использовании `bindView()` берёт эти ссылки из `tag` и обновляет все три значения. [Создание и заполнение строки](../app/src/main/java/com/example/game2048/ui/GameHistoryAdapter.kt#L30)

**Демонстрация.** Открыть «Статистика». У каждой записи видно номер, дату и максимальную плитку. Нажатие на запись открывает редактирование плитки, долгое нажатие — подтверждение удаления. [Обработка событий списка](../app/src/main/java/com/example/game2048/ui/StatsDialog.kt#L81)

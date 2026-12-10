<h1 align="center">
  <img src="app/src/main/res/drawable-xxxhdpi/logo_2048.webp" width="200" alt="2048">
</h1>

<p align="center">Лабораторные работы по мобильной разработке на Android</p>

В рамках курса я решил постепенно собрать 2048 на Kotlin и XML. Каждая лабораторная дополняет то, что уже есть в приложении. Например, в четвёртой я вывел историю игр в виде списка, а в седьмой добавил возможность редактировать записи прямо в этом списке.

**Сейчас поле демонстрационное.** Расстановка плиток задана заранее. Свайпы, объединение плиток и подсчёт очков пока не реализованы. Результаты можно добавлять вручную через «Статистику».

## Что где смотреть

| ЛР | Что реализовано | Код |
| --- | --- | --- |
| 3 | Адаптивная разметка, анимация плиток, смена языка | [Разметка](app/src/main/res/layout/) · [Меню настроек](app/src/main/java/com/example/game2048/ui/GameMenus.kt) |
| 4 | История игр в `ListView` с собственным `CursorAdapter` | [Адаптер](app/src/main/java/com/example/game2048/ui/GameHistoryAdapter.kt) · [Элемент списка](app/src/main/res/layout/item_result.xml) |
| 5 | Переход к игре через явный `Intent` и открытие статьи через `ACTION_VIEW` | [Главное меню](app/src/main/java/com/example/game2048/StartMenuActivity.kt) |
| 6 | Переключение фрагментов на экране правил и обработка поворота телефона | [RulesActivity](app/src/main/java/com/example/game2048/RulesActivity.kt) · [Фрагменты](app/src/main/java/com/example/game2048/ui/RulesFragments.kt) · [Акселерометр](app/src/main/java/com/example/game2048/ui/RulesTiltListener.kt) |
| 7 | Добавление, чтение, изменение и удаление результатов в SQLite | [Работа с БД](app/src/main/java/com/example/game2048/history/db/GameHistoryDbHelper.kt) · [Статистика](app/src/main/java/com/example/game2048/ui/StatsDialog.kt) |

## Как посмотреть в приложении

После запуска нажмите **«Начать игру»**.

- **Правила игры** открываются через троеточие. В портретной ориентации можно переключаться между описанием и схемой. Если повернуть телефон горизонтально, оба фрагмента появятся на экране одновременно.
- **Статистика** открывает историю игр. Нажмите «Добавить результат» и выберите максимальную плитку. Дата подставится автоматически. Чтобы изменить запись, нажмите на неё. Для удаления удерживайте строку.

## Сборка

Для сборки нужны JDK 17 и Android SDK 37. Откройте корень проекта в Android Studio и запустите модуль `app` на устройстве или эмуляторе с Android 7.0 и выше.

Собрать отладочный APK из терминала можно одной командой.

```bash
./gradlew assembleDebug
```

Готовый файл — `app/build/outputs/apk/debug/app-debug.apk`.

## Конспекты и отчёты

[Ресурсы и сборка APK](android_resources_build_and_ui.md) · [Интерфейс](lab3_android_summary.md) · [Отчёт по ЛР 3](lab3_report.md) · [Списки и адаптеры](lab4_android_summary.md) · [SQLite](lab7_report.md)

# Лабораторная 3. Ресурсы, анимация и локализация

Источник — `LAB_Android_v2.doc`, разделы 3А.1–3А.5.

## Краткая теория

Приложение хранит строки, цвета, размеры и стили в `res/values`, разметки — в `res/layout`, изображения — в `res/drawable*`, анимации — в `res/anim`, меню — в `res/menu`. Ресурс определяется парой **тип и имя**. Для `<string name="rule_merge">` это `@string/rule_merge` в XML и `R.string.rule_merge` в Kotlin. У файла `tile_appear.xml` из `res/anim` имя ресурса берётся из имени файла. Квалификаторы вроде `-en` и `-land` дают альтернативы с тем же идентификатором.

Ресурс может ссылаться на другой ресурс. Например, разметка подключает фон по `@drawable/bg_arena_screen`, а XML этого фона использует цвета из `@color/…`. Стиль объединяет атрибуты виджета, тема применяет общие значения на уровне приложения или экрана. [Фон](../app/src/main/res/drawable/bg_arena_screen.xml) · [Стили](../app/src/main/res/values/styles.xml) · [Тема](../app/src/main/res/values/themes.xml)

## Чеклист

### 3.1. Строки, цвета и прозрачность

- [x] Вынести цвета фона и элементов в `colors.xml`, использовать их по ссылкам в XML. [Палитра](../app/src/main/res/values/colors.xml) · [Цвет текста в правилах](../app/src/main/res/layout/fragment_rules_description.xml)
- [x] Использовать прозрачность. Например, `glass_pause` задан в формате `#AARRGGBB` со значением альфа-канала `65` в шестнадцатеричной записи. [Цвета стекла](../app/src/main/res/values/colors.xml) · [Стили кнопок](../app/src/main/res/values/styles.xml)
- [x] Использовать HTML-разметку в строковом ресурсе. `<b>` выделяет равенство в правилах, а `TextView` получает оформленный текст через `@string/rule_merge`. [Строка](../app/src/main/res/values/strings.xml#L52) · [TextView](../app/src/main/res/layout/fragment_rules_description.xml#L7)

### 3.2. Изображения, анимация, меню и язык

- [x] Добавить изображения. Стартовый экран показывает WebP-логотип через `ImageView`, фрагмент правил использует векторную схему слияния. [Логотип](../app/src/main/res/drawable-xxxhdpi/logo_2048.webp) · [Схема](../app/src/main/res/drawable/figure_merge.xml)
- [x] Добавить анимацию в игре. Стартовые плитки увеличиваются и проявляются через XML-анимацию, а при свайпе плитки двигаются по рассчитанным траекториям. [XML-анимация](../app/src/main/res/anim/tile_appear.xml) · [Запуск анимации](../app/src/main/java/com/example/game2048/ui/GameBoardView.kt#L145) · [Свайп](../app/src/main/java/com/example/game2048/ui/SwipeAnimation.kt)
- [x] Показать меню. В игре есть отдельные `PopupMenu` для действий и настроек языка. [Меню действий](../app/src/main/res/menu/game_actions.xml) · [Меню языка](../app/src/main/res/menu/settings_languages.xml) · [Обработчики](../app/src/main/java/com/example/game2048/ui/GameMenus.kt)
- [x] Переключать русский и английский из пользовательского меню. `AppCompatDelegate.setApplicationLocales()` задаёт локаль, ресурсы подбираются из `values` или `values-en`. [Переключатель](../app/src/main/java/com/example/game2048/ui/GameMenus.kt#L16) · [Русские строки](../app/src/main/res/values/strings.xml) · [Английские строки](../app/src/main/res/values-en/strings.xml)

## Как это видно в коде

```xml
<string name="rule_merge">Плитки одного номинала складываются: <b>2 + 2 = 4</b>.</string>
```

```xml
<TextView style="@style/GameRuleText" android:text="@string/rule_merge" />
```

В английской локали тот же ID даёт английский текст, а стиль и разметка остаются общими. [Английский вариант](../app/src/main/res/values-en/strings.xml#L49)

**Демонстрация.** Открыть стартовый экран и посмотреть логотип. Начать новую игру, чтобы увидеть появление плиток. Через шестерёнку выбрать English, затем открыть Rules и посмотреть выделенное равенство.

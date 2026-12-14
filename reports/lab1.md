# Лабораторная 1. Первый Android-проект и разметка

Источник — `LAB_Android_v2.doc`, разделы 1А.1–1А.4.

## Краткая теория

Модуль Android-приложения объединяет исходники, манифест и ресурсы. Манифест объявляет компоненты приложения. XML в `res/layout` описывает дерево интерфейса. `View` — отдельный элемент, а `ViewGroup` размещает дочерние элементы. `LinearLayout` выстраивает их в ряд или колонку, `FrameLayout` позволяет наложить один элемент поверх другого, `ConstraintLayout` задаёт положение через связи между элементами. `dp` используют для размеров и отступов, `sp` — для размера текста.

## Чеклист задания 1А.4

- [x] Подобрать 2–3 формы под приложение. В 2048 три формы: старт, поле и правила. [Старт](../app/src/main/res/layout/activity_start_menu.xml) · [Игра](../app/src/main/res/layout/activity_main.xml) · [Правила](../app/src/main/res/layout/activity_rules.xml)
- [x] Разместить служебные действия. Стартовый экран содержит «Начать игру», игровой — «Новая игра», «Пауза» и «Статистика». «Уровень сложности» в методичке приведён как пример кнопки. [Стартовый экран](../app/src/main/res/layout/activity_start_menu.xml) · [Игровые кнопки](../app/src/main/res/layout/game_controls.xml)

## Как это видно в коде

В основной форме `LinearLayout` располагает блоки вертикально. Ниже сокращённый фрагмент с реальными ресурсами.

```xml
<include layout="@layout/game_header" />
<include layout="@layout/game_scores" />
<include layout="@layout/game_board" />
<include layout="@layout/game_controls" />
```

Эти же блоки переиспользуются в широкой форме. Внутри поля `SquareBoardFrame` удерживает квадратную область, а текст паузы накладывается поверх поля. [Обычная форма](../app/src/main/res/layout/activity_main.xml) · [Широкая форма](../app/src/main/res/layout/game_screen_wide.xml) · [Поле](../app/src/main/res/layout/game_board.xml)

**Демонстрация.** Открыть приложение, нажать «Начать игру» и открыть «Правила игры» через меню с троеточием. При запуске из Android Studio выбирается модуль `app`, а стартовый экран определяется фильтром `MAIN` + `LAUNCHER` в манифесте. [Настройка модуля](../app/build.gradle.kts) · [Точка входа](../app/src/main/AndroidManifest.xml)

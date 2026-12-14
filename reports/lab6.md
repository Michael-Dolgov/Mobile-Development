# Лабораторная 6. Фрагменты и адаптивная разметка

Источник — `LAB_Android_v2.doc`, разделы 6А.1–6А.2, задание 6.3.

## Краткая теория

`Activity` предоставляет окно и размещает контейнеры. `Fragment` управляет частью экрана и собственным циклом жизни. Дерево `View` фрагмента создаётся из его layout и добавляется в контейнер. Самим фрагментом управляет `FragmentManager` через транзакции. Методичка показывает два приёма: динамически менять содержимое контейнера и задавать альтернативную разметку с несколькими панелями. В правилах 2048 эти приёмы работают вместе.

## Чеклист задания 6.3

- [x] Реализовать хотя бы одну страницу с фрагментами. Экран правил использует `RulesDescriptionFragment` и `RulesIllustrationFragment`, каждый со своим XML. [Классы](../app/src/main/java/com/example/game2048/ui/RulesFragments.kt) · [Текст](../app/src/main/res/layout/fragment_rules_description.xml) · [Схема](../app/src/main/res/layout/fragment_rules_illustration.xml)
- [x] Динамически менять фрагмент. В портрете вкладки «Описание» и «Схема» подставляют содержимое в `rulesContent` через `replace()`. [Обработчик вкладок и транзакция](../app/src/main/java/com/example/game2048/RulesActivity.kt#L27)
- [x] Показать работу альтернативной разметки. Android выбирает XML из `layout-land`, а `RulesActivity` добавляет второй фрагмент в `rulesSide`. Обе части видны рядом. При возвращении в портрет сохраняется выбранная вкладка. [Портрет](../app/src/main/res/layout/rules_panels.xml) · [Альбомная разметка](../app/src/main/res/layout-land/rules_panels.xml) · [Сохранение вкладки](../app/src/main/java/com/example/game2048/RulesActivity.kt#L63)

## Как это видно в коде

```kotlin
val landscape = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
showRules(showBoth = landscape)
```

Внутри `showRules()` менеджер проверяет, какие фрагменты уже восстановлены. Он заменяет основное содержимое при смене вкладки, добавляет боковую схему для двух панелей и применяет транзакцию, если есть изменения. [RulesActivity.kt](../app/src/main/java/com/example/game2048/RulesActivity.kt#L34)

**Демонстрация.** Открыть «Правила игры» в портретной ориентации и переключить вкладку. Повернуть телефон при включённом системном автоповороте: вкладки скроются, а схема и описание появятся рядом. При возврате в портрет снова отображается выбранная вкладка.

# Лабораторная работа 3А

## Работа с ресурсами Android

## Цель работы

Освоить внешние ресурсы Android и научиться использовать их в приложении:

- строки;
- цвета;
- размеры;
- стили;
- изображения;
- XML-разметку;
- анимацию;
- меню;
- локализацию.

## 1. Зачем ресурсы отделяют от кода

В Android внешний вид и данные приложения обычно хранят отдельно от Java/Kotlin-кода.

Это позволяет:

- менять интерфейс без изменения логики приложения;
- переиспользовать цвета, строки и размеры;
- создавать варианты интерфейса для разных экранов;
- поддерживать разные языки;
- использовать разные изображения и разметки для разных конфигураций устройства.

Ресурсы хранятся в каталоге:

```text
app/src/main/res/
```

## 2. Основные каталоги ресурсов

| Каталог | Назначение |
|---|---|
| `values` | строки, цвета, размеры, стили, массивы |
| `layout` | XML-разметка экранов |
| `drawable` | изображения и XML-графика |
| `mipmap` | иконки приложения |
| `anim` | XML-анимации |
| `menu` | XML-описание меню |
| `raw` | произвольные файлы |
| `xml` | другие XML-конфигурации |
| `assets` | произвольные файлы и вложенные каталоги |

Имена ресурсов должны содержать только строчные латинские буквы, цифры и символ `_`.

Правильно:

```text
main_background.png
```

Неправильно:

```text
Main Background.png
```

## 3. Класс `R`

Android автоматически создаёт класс `R`, содержащий ссылки на ресурсы.

Примеры:

```java
R.string.app_name
R.color.button_color
R.drawable.logo
R.layout.activity_main
R.id.button1
R.menu.menu_main
```

Класс `R` вручную не редактируют.

Запись `R.string.hello` означает:

- `R` — таблица ресурсов приложения;
- `string` — тип ресурса;
- `hello` — имя ресурса.

## 4. Строковые ресурсы

Строки хранятся в файле:

```text
res/values/strings.xml
```

Пример:

```xml
<resources>
    <string name="app_name">App Listener</string>
    <string name="button1">Кнопка 1</string>
    <string name="button1_pressed">Нажата кнопка 1</string>
</resources>
```

Использование в XML:

```xml
android:text="@string/button1"
```

Использование в Java:

```java
textView.setText(R.string.button1_pressed);
```

Использование в Kotlin:

```kotlin
textView.setText(R.string.button1_pressed)
```

В строках можно использовать HTML-теги:

```xml
<string name="important"><b>Важный текст</b></string>
```

Основные теги:

- `<b>` — жирный текст;
- `<i>` — курсив;
- `<u>` — подчёркнутый текст.

## 5. Цветовые ресурсы

Цвета хранятся в файле:

```text
res/values/colors.xml
```

Пример:

```xml
<resources>
    <color name="button_color1">#FF2A25</color>
    <color name="button_color2">#FFF841</color>
    <color name="button_color3">#57FF3A</color>
    <color name="screen_background">#30FCFF</color>
    <color name="button_text_color">#FFFFFF</color>
</resources>
```

Форматы цветов:

```text
#RGB
#ARGB
#RRGGBB
#AARRGGBB
```

В формате `#AARRGGBB` первые две цифры задают прозрачность.

Использование:

```xml
android:background="@color/button_color1"
android:textColor="@color/button_text_color"
```

## 6. Размеры

Размеры рекомендуется хранить в:

```text
res/values/dimens.xml
```

Пример:

```xml
<resources>
    <dimen name="screen_margin">16dp</dimen>
    <dimen name="large_text">20sp</dimen>
</resources>
```

Основные единицы:

- `dp` — размеры элементов, отступы и поля;
- `sp` — размеры текста с учётом настроек пользователя;
- `px` — реальные пиксели, использовать нежелательно;
- `mm`, `in`, `pt` — физические единицы измерения.

## 7. Стили и темы

Стиль объединяет несколько свойств View в один набор.

Пример:

```xml
<style name="ButtonStyle">
    <item name="android:textSize">18sp</item>
    <item name="android:textColor">@color/button_text_color</item>
    <item name="android:padding">12dp</item>
</style>
```

Применение стиля:

```xml
style="@style/ButtonStyle"
```

Стиль можно унаследовать:

```xml
<style name="SmallButton" parent="ButtonStyle">
    <item name="android:textSize">14sp</item>
</style>
```

## 8. XML-разметка

Разметка хранится в каталоге:

```text
res/layout/
```

Пример:

```xml
<LinearLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="@color/screen_background">

    <TextView
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="@string/app_name" />

</LinearLayout>
```

Подключение разметки в Activity:

```java
setContentView(R.layout.activity_main);
```

`activity_main` — имя файла `activity_main.xml` без расширения.

Разметка отделяет внешний вид от логики приложения.

## 9. Изображения

Изображения размещаются, например, в:

```text
res/drawable/
```

Пример:

```text
res/drawable/logo.png
```

Использование в `ImageView`:

```xml
<ImageView
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:src="@drawable/logo" />
```

В документе рассматриваются PNG, JPEG, GIF, XML-drawable и NinePatch-изображения.

## 10. Анимация

XML-анимации хранятся в:

```text
res/anim/
```

Пример анимации вращения, уменьшения и исчезновения:

```xml
<set xmlns:android="http://schemas.android.com/apk/res/android">
    <rotate
        android:fromDegrees="0"
        android:toDegrees="360"
        android:pivotX="50%"
        android:pivotY="50%"
        android:duration="1000" />

    <scale
        android:fromXScale="1.0"
        android:toXScale="0.0"
        android:fromYScale="1.0"
        android:toYScale="0.0"
        android:pivotX="50%"
        android:pivotY="50%"
        android:duration="1000" />

    <alpha
        android:fromAlpha="1.0"
        android:toAlpha="0.0"
        android:duration="1000" />
</set>
```

Виды анимации:

- `rotate` — вращение;
- `scale` — изменение размера;
- `translate` — перемещение;
- `alpha` — изменение прозрачности.

Загрузка и запуск в Java:

```java
Animation animation = AnimationUtils.loadAnimation(
        this,
        R.anim.animation_one
);

imageView.startAnimation(animation);
```

Также можно создать покадровую анимацию через `animation-list`, где последовательно показываются несколько изображений.

## 11. Меню

Меню описывается в XML-файле каталога:

```text
res/menu/
```

Пример:

```xml
<menu xmlns:android="http://schemas.android.com/apk/res/android">
    <item
        android:id="@+id/action_settings"
        android:title="@string/action_settings" />
</menu>
```

Подключение меню в Activity:

```java
@Override
public boolean onCreateOptionsMenu(Menu menu) {
    getMenuInflater().inflate(R.menu.menu_main, menu);
    return true;
}
```

Обработка нажатия:

```java
@Override
public boolean onOptionsItemSelected(MenuItem item) {
    int id = item.getItemId();

    if (id == R.id.action_settings) {
        // Действие для пункта Settings
        return true;
    }

    return super.onOptionsItemSelected(item);
}
```

Меню может быть главным или контекстным.

## 12. Локализация

Ресурсы для разных языков хранятся в отдельных каталогах:

```text
res/values/strings.xml
res/values-ru/strings.xml
res/values-en/strings.xml
```

Имена строк должны совпадать, а значения — отличаться.

Русский вариант:

```xml
<resources>
    <string name="app_name">Моё приложение</string>
    <string name="hello">Привет!</string>
</resources>
```

Английский вариант:

```xml
<resources>
    <string name="app_name">My Application</string>
    <string name="hello">Hello!</string>
</resources>
```

Android автоматически выбирает нужный вариант по языку устройства.

`res/values/` считается вариантом по умолчанию и должен содержать все обязательные строки.

Регион можно указывать отдельно, например:

```text
values-en-rUS
values-en-rGB
```

## Задание 3.1

В существующем приложении с текстом и тремя кнопками необходимо:

1. Создать `res/values/colors.xml`.
2. Добавить цвета для трёх кнопок.
3. Добавить цвет фона экрана.
4. Добавить цвет текста кнопок.
5. Подключить цвета в XML-разметке.
6. Поэкспериментировать с цветами и прозрачностью.
7. Использовать HTML-теги в строковых ресурсах.
8. Проверить результат после запуска приложения.
9. При необходимости вынести размеры в `dimens.xml`.
10. При необходимости объединить общие свойства кнопок в стиль.

## Задание 3.2

Общая часть:

1. Дополнить приложение изображениями.
2. Поместить изображения в `res/drawable/`.
3. Добавить русскую и английскую локализацию.
4. Предусмотреть изменение языка через меню пользователя, если это требуется формулировкой задания.

Дополнительные требования по типу приложения:

- шашки, пятнашки, шагомер — добавить анимацию;
- расписание, планировщик дел, туристический гид, приложение помощи, разговорник, фотоальбом, подсчёт калорий — добавить меню.

Для приложения-игры 2048 разумно реализовать:

1. Использование drawable-ресурсов для плиток и элементов интерфейса.
2. Анимацию появления или перемещения плиток.
3. Меню с пунктами «Новая игра», «Настройки», «Статистика» или «О приложении».
4. Русские и английские строки.
5. Ресурсы цветов в `colors.xml`.
6. Ресурсы размеров в `dimens.xml`.

## Важные исправления устаревших примеров

В старых примерах встречается:

```xml
android:layout_width="fill_parent"
```

В современных проектах используйте:

```xml
android:layout_width="match_parent"
```

Комментарии в XML записываются так:

```xml
<!-- Комментарий -->
```

а не так:

```xml
// Комментарий
```

Файл с цветами обычно называется `colors.xml`, а не `color.xml`, хотя технически оба имени допустимы.

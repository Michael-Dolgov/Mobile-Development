# Сборка Android проекта и ресурсы

## 1. Что отвечает за сборку проекта

Сборку Android-приложения обычно организуют несколько компонентов:

- **Gradle** — система сборки. Она запускает задачи, обрабатывает зависимости и определяет порядок действий.
- **Android Gradle Plugin AGP** — плагин Android для Gradle. Он добавляет задачи Android: обработку ресурсов, создание `R`, сборку APK, подпись и другие операции.
- **AAPT2** — инструмент Android Asset Packaging Tool 2. Он компилирует и упаковывает ресурсы Android.
- **Kotlin/Javac** — компиляторы исходного кода.
- **D8** — преобразует байткод JVM в формат `DEX`, который исполняется Android Runtime.
- **R8** — при необходимости уменьшает, оптимизирует и запутывает код. Обычно используется для release-сборки.
- **zipalign** — выравнивает содержимое APK.
- **apksigner** — подписывает APK цифровой подписью.

В проекте команда примерно такого вида запускает сборку debug APK:

```bash
./gradlew :app:assembleDebug
```

`app` — модуль приложения, а `assembleDebug` — задача сборки debug-варианта.

## 2. Как проект превращается в APK

### Шаг 1. Gradle читает конфигурацию

Gradle читает:

- `settings.gradle.kts` — какие модули входят в проект;
- `build.gradle.kts` — плагины и общие настройки;
- `app/build.gradle.kts` — настройки Android-модуля;
- `gradle/libs.versions.toml` — версии библиотек и плагинов;
- `gradle.properties` — параметры Gradle и Android;
- `local.properties` — локальный путь к Android SDK.

Например, в `app/build.gradle.kts` задаются:

```kotlin
android {
    namespace = "com.example.game2048"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.example.game2048"
        minSdk = 24
        targetSdk = 37
    }
}
```

Gradle также разрешает зависимости из `dependencies`, например AndroidX и Material.

### Шаг 2. Обрабатываются ресурсы

Ресурсы из каталога `res` обрабатывает **AAPT2**.

На стадии compile AAPT2 отдельно компилирует ресурсы:

- XML-разметки;
- строки;
- цвета;
- размеры;
- drawable-ресурсы;
- меню;
- анимации;
- другие поддерживаемые XML-файлы.

На стадии link AAPT2:

1. объединяет ресурсы приложения и библиотек;
2. учитывает варианты ресурсов и qualifiers, например `values-ru` или `layout-land`;
3. назначает ресурсам числовые идентификаторы;
4. создаёт таблицу ресурсов;
5. генерирует классы `R`;
6. подготавливает итоговые ресурсы для APK.

### Шаг 3. Компилируются Kotlin и Java

Kotlin и Java не попадают в APK в исходном виде.

Процесс выглядит так:

```text
Kotlin/Java
    ↓
байткод JVM .class
    ↓
D8
    ↓
DEX-файлы
```

DEX — формат байткода, который используется Android Runtime.

### Шаг 4. Обрабатывается AndroidManifest.xml

В манифесте находятся важные сведения о приложении:

- имя пакета и компоненты;
- Activity, Service, Receiver и Provider;
- разрешения;
- точка запуска приложения;
- поддерживаемые конфигурации.

AGP объединяет манифест приложения с манифестами подключённых библиотек. Этот процесс называется manifest merger.

### Шаг 5. Создаётся APK

В APK помещаются:

- DEX-файлы с кодом;
- скомпилированные ресурсы;
- `AndroidManifest.xml`;
- изображения и другие assets;
- native-библиотеки, если они используются.

Упрощённо APK можно представить так:

```text
app.apk
├── AndroidManifest.xml
├── classes.dex
├── resources.arsc
├── res/
└── assets/
```

В реальном APK XML часто находится в бинарном скомпилированном виде, поэтому его нельзя рассматривать как обычный текстовый XML после сборки.

### Шаг 6. APK выравнивается и подписывается

Перед установкой APK должен быть подписан.

- **debug APK** подписывается отладочным ключом автоматически;
- **release APK** подписывается ключом разработчика или организации.

После этого APK можно устанавливать на устройство, если версия Android и подпись подходят.

Итоговая схема:

```text
Gradle + AGP
       ├── AAPT2: ресурсы → таблица ресурсов и R
       ├── Kotlin/Java → .class
       ├── D8/R8: .class → classes.dex
       ├── Manifest merger
       └── упаковка → выравнивание → подпись
                                      ↓
                                    APK
```

## 3. Что такое класс R

`R` — автоматически генерируемый класс-связка между ресурсами и кодом.

Для каждого типа ресурса у него есть вложенный класс:

```text
R.string
R.color
R.dimen
R.drawable
R.layout
R.id
R.menu
```

Например, файл:

```text
res/values/strings.xml
```

содержит:

```xml
<resources>
    <string name="hello">Привет!</string>
</resources>
```

После обработки ресурса появляется ссылка:

```java
R.string.hello
```

Важно: `R.string.hello` — это не сама строка `"Привет!"`, а числовой идентификатор ресурса. По этому идентификатору Android позже находит фактическое значение в таблице ресурсов.

Получить значение строки можно так:

```java
String text = getString(R.string.hello);
```

А некоторые методы умеют принять идентификатор напрямую:

```java
textView.setText(R.string.hello);
Toast.makeText(this, R.string.hello, Toast.LENGTH_SHORT).show();
```

## 4. Почему путь `res/values/strings.xml`, а обращение `R.string.hello`

Здесь используются две разные системы именования.

### Путь в проекте

```text
res/values/strings.xml
```

означает:

- `res` — общий каталог ресурсов;
- `values` — каталог простых значений;
- `strings.xml` — XML-файл, содержащий строковые ресурсы.

### Имя в классе R

```java
R.string.hello
```

означает:

- `R` — таблица ресурсов приложения;
- `string` — тип ресурса;
- `hello` — имя конкретного ресурса.

Имя файла `strings.xml` не становится частью обращения `R.string.hello`. Тип `string` определяется содержимым XML и тегом `<string>`, а имя `hello` берётся из атрибута `name`.

Например:

```xml
<string name="button_title">Начать</string>
```

обращается как:

```java
R.string.button_title
```

Это не прямой доступ к папкам. Папки и имена файлов нужны для того, чтобы AAPT2 классифицировал ресурсы, а класс `R` предоставляет удобный типизированный интерфейс к результату этой обработки.

## 5. Как работают ссылки в XML

В XML Android используется запись:

```xml
android:text="@string/hello"
android:background="@color/screen_background"
android:src="@drawable/logo"
```

Формат:

```text
@тип/имя
```

Примеры:

```text
@string/hello
@color/button_color
@layout/activity_main
@drawable/logo
@id/button1
```

Запись:

```xml
android:id="@+id/button1"
```

означает: создать идентификатор `button1`, если его ещё нет, и назначить его View.

В коде этот же идентификатор используется так:

```java
Button button = findViewById(R.id.button1);
```

## 6. Как работает XML-разметка

Если Activity выполняет:

```java
setContentView(R.layout.activity_main);
```

происходит следующее:

1. `R.layout.activity_main` передаёт идентификатор разметки.
2. Android находит скомпилированный XML в таблице ресурсов.
3. `LayoutInflater` читает описание разметки.
4. Для XML-тегов создаются реальные объекты View.
5. Android строит дерево View.
6. Activity получает готовый интерфейс.

Например:

```xml
<LinearLayout>
    <TextView />
    <Button />
</LinearLayout>
```

превращается в дерево объектов:

```text
LinearLayout
├── TextView
└── Button
```

## 7. Чем отличаются `res` и `assets`

`res` предназначен для ресурсов, которыми Android умеет управлять:

- строками;
- цветами;
- layout;
- drawable;
- меню;
- вариантами для разных языков и экранов.

`assets` предназначен для произвольных файлов и вложенных каталогов. Android не создаёт для них ссылки `R.<type>.<name>`.

## 8. XML или Jetpack Compose

XML-разметка не устарела и не удалена. Она называется View-based UI и по-прежнему поддерживается Android SDK, AndroidX и Android Studio.

Для новых проектов Google активно рекомендует **Jetpack Compose** — современный декларативный способ создания интерфейса на Kotlin.

### XML-подход

Интерфейс описывается XML-файлом:

```xml
<Button
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="@string/start" />
```

В Activity разметка подключается:

```kotlin
setContentView(R.layout.activity_main)
```

### Compose-подход

Интерфейс описывается Kotlin-кодом:

```kotlin
@Composable
fun StartButton() {
    Button(onClick = { /* действие */ }) {
        Text("Начать")
    }
}
```

В Activity:

```kotlin
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            StartButton()
        }
    }
}
```

### Главное различие

XML описывает структуру View, а Compose описывает функцию, которая строит интерфейс из состояния.

В XML обычно используются:

- `View`;
- `ViewGroup`;
- `ConstraintLayout`;
- `TextView`;
- `Button`;
- `RecyclerView`.

В Compose используются:

- `@Composable`-функции;
- `Column`;
- `Row`;
- `Box`;
- `Text`;
- `Button`;
- `LazyColumn`.

## 9. Что выбрать для учебного проекта

Если лабораторная требует работать с `res`, `strings.xml`, `colors.xml`, `drawable`, `anim`, меню и локализацией, нужно использовать XML-разметку. Именно это проверяет задание.

Compose не отменяет ресурсы: строки, цвета, изображения и локализация всё равно могут храниться в ресурсах Android.

Практическое правило:

- для этой лабораторной — оставить XML и реализовать требования из `res`;
- для нового современного проекта — можно выбрать Jetpack Compose;
- для существующего XML-проекта не нужно переписывать интерфейс только потому, что появился Compose.

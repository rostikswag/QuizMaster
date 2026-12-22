<p align="center">
  <img src="docs/header.svg" width="100%" alt="Quiz — викторина для Android на Java и XML. Две темы, 20 вопросов и четыре варианта ответа." />
</p>

<p align="center">
  <strong><a href="https://github.com/rostikswag/QuizMaster/blob/main/downloads/Quiz.apk?raw=true">Скачать APK · 528 КБ</a></strong>
  &nbsp; · &nbsp;
  <a href="https://github.com/rostikswag/QuizMaster/archive/refs/heads/main.zip">Проект для Android Studio</a>
  &nbsp; · &nbsp;
  <a href="docs/Quiz-Report.pdf">Отчёт в PDF</a>
</p>

Что означает «Окак» и сколько бит в байте? В **Quiz** можно проверить себя в двух викторинах. В «Мемах» подсказкой служит картинка, а в «Информатике» встречаются вопросы о компьютерах и программировании. После каждого ответа приложение показывает правильный вариант и короткое объяснение.

<p align="center">
  <img width="30%" src="docs/home.png" alt="Выбор раздела между мемами и информатикой" />
  &nbsp;
  <img width="30%" src="docs/after.png" alt="Верный ответ и пояснение к мему с котом" />
  &nbsp;
  <img width="30%" src="docs/scoreB.png" alt="Результат по информатике в тёмной теме" />
</p>

## Как попробовать

1. Установите [Quiz.apk](downloads/Quiz.apk) на телефон с Android 8.0 или новее. В репозитории находится учебная отладочная сборка версии 1.0.
2. Выберите тему и нажмите один из четырёх вариантов. Верный ответ приносит один балл. Исправить выбор в той же попытке нельзя.
3. Прочитайте пояснение и нажмите **Дальше**. После десятого вопроса сравните результат с личным рекордом.

Приложение работает без интернета. В настройках можно выбрать русский или английский язык, светлую или тёмную тему и один из трёх значков. Выбранная фотография меняет логотип внутри Quiz и подходит для отдельного ярлыка на рабочем столе, если устройство поддерживает его создание.

<details>
<summary><strong>Ещё три экрана — вопрос, разбор ошибки и настройки</strong></summary>
<p align="center">
  <img width="30%" src="docs/meme.png" alt="Вопрос про кота в капюшоне" />
  &nbsp;
  <img width="30%" src="docs/mistake.png" alt="Неверный выбор выделен красным, верный — зелёным" />
  &nbsp;
  <img width="30%" src="docs/darksettings.png" alt="Настройки на английском с фотографией для ярлыка" />
</p>
</details>

## Где посмотреть код

| Что изучить | Файлы проекта |
| --- | --- |
| Выбор темы и переход между экранами | [MainActivity.java](app/src/main/java/ru/study/quiz/MainActivity.java) |
| Наборы вопросов, индексы ответов и картинки | [Question.java](app/src/main/java/ru/study/quiz/Question.java) · [Русский](app/src/main/res/values/questions.xml) · [English](app/src/main/res/values-en/questions.xml) |
| Подсчёт баллов и защита от повторного ответа | [QuizGame.java](app/src/main/java/ru/study/quiz/QuizGame.java) |
| Кнопки, пояснения, поворот экрана и результат | [QuizActivity.java](app/src/main/java/ru/study/quiz/QuizActivity.java) · [Разметка экранов](app/src/main/res/layout) |
| Хранение настроек и выбор языка | [BaseActivity.java](app/src/main/java/ru/study/quiz/BaseActivity.java) · [SettingsActivity.java](app/src/main/java/ru/study/quiz/SettingsActivity.java) |
| Значки приложения и пользовательский ярлык | [LauncherIcon.java](app/src/main/java/ru/study/quiz/LauncherIcon.java) · [CustomShortcut.java](app/src/main/java/ru/study/quiz/CustomShortcut.java) |

### Как проверяется ответ

В первом вопросе о коте верен вариант B. Его индекс равен 1, поскольку нумерация начинается с нуля. Метод [answer()](app/src/main/java/ru/study/quiz/QuizGame.java#L21-L26) обрабатывает первый допустимый выбор и запоминает его.

```java
boolean answer(int option) {
    if (isFinished() || selected != -1 || option < 0 || option >= 4) return false;
    selected = option;
    if (option == current().correct) score++;
    return true;
}
```

Возвращаемое значение отвечает на вопрос «Принят ли выбор?». Балл начисляется только при совпадении индексов. Такой подход позволяет показать пояснение и после ошибки.

## Сборка в Android Studio

1. Скачайте проект или клонируйте репозиторий. Откройте каталог с файлом `settings.gradle` через **File → Open**.
2. Для Gradle выберите JDK 17 или 21. Установите Android SDK Platform 35 и Build-Tools 35.0.0. При первой синхронизации понадобится интернет.
3. Выберите **app**, телефон или эмулятор с API 26 и выше. Нажмите **Run**.

| Параметр | Значение |
| --- | --- |
| Язык и интерфейс | Java 17, Android Views, XML |
| Версии Android SDK | minSdk 26, compileSdk 35, targetSdk 35 |
| Сборка | Android Gradle Plugin 8.9.2, Gradle Wrapper 8.11.1 |
| Хранение | SharedPreferences для рекордов и настроек, отдельный файл для миниатюры |

### Проверка проекта

Семь [тестов JUnit](app/src/test/java/ru/study/quiz/QuizGameTest.java) проверяют логику викторины. На эмуляторе Android 8.1 обе темы пройдены на русском и английском. Попытка без ошибок дала 10 из 10, с одной ошибкой — 9 из 10.

**Windows PowerShell**

```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug
```

**Linux и macOS**

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug
```

Новая сборка появится в `app/build/outputs/apk/debug/app-debug.apk`. Готовый файл для установки хранится отдельно в [downloads](downloads).

<details>
<summary>Контрольная сумма SHA-256 опубликованного APK</summary>

```text
b735aea61a7241cc366a37a05773ff6d138544ffd5ce047ceac12851fe824ed1
```

</details>

## Материалы проекта

[Отчёт о разработке и тестировании](docs/Quiz-Report.pdf) · [Источники вопросов и изображений](SOURCES.md)

Для «Мемов» адаптированы задания двух тестов Pikuco. Ссылки на оба теста и на каждую из десяти картинок приведены в списке источников.

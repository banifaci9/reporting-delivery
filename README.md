# 4.1. Репортинг — Allure и Selenide

Задача №1 курса AQA Нетологии. Тест планирует встречу для доставки карты, повторно отправляет форму с новой датой, подтверждает перенос и проверяет полное уведомление с новой датой.

## Локальный запуск

Нужны JDK 11, Chrome и [Allure Commandline](https://allurereport.org/docs/v2/install-for-windows/), доступный через команду `allure`. Gradle установлен через Wrapper проекта.

1. В первом терминале PowerShell из корня проекта запустите приложение:

   ```powershell
   java -jar .\artifacts\app-replan-delivery.jar
   ```

2. Во втором терминале запустите тест:

   ```powershell
   .\gradlew.bat clean test -Dselenide.headless=true
   ```

3. Откройте отчёт в браузере:

   ```powershell
   allure serve .\build\allure-results
   ```

На Linux и macOS используется `./gradlew` и пути с `/`. Чтобы сохранить HTML-отчёт, выполните `allure generate build/allure-results --clean -o build/allure-report`.

Allure показывает действия и проверки Selenide. При падении проверки listener прикрепляет скриншот страницы, а при успешном переносе тест прикрепляет скриншот финального уведомления.

## Скриншоты локального отчёта

**Итоги прогона**

![Обзор Allure с одним успешно пройденным тестом](docs/allure-overview.png)

**Сценарий и приложенный скриншот**

![Детали теста в Allure с уведомлением о переносе встречи](docs/allure-attachment.png)

## Известный дефект приложения

Форма может отклонить корректное имя с буквой «ё». Генератор сохраняет эту букву в тестовых данных. Шаги воспроизведения и скриншот описаны в [issue исходного проекта Patterns](https://github.com/banifaci9/patterns-delivery/issues/1).

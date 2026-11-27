# Icons8: 10 веб-сценариев и 10 JSON REST-тестов

Учебный проект для портфолио: Java 21+, Playwright Java, JUnit 5, Gradle Wrapper, Allure и Docker. Тесты обращаются к реальному Icons8 без учётной записи, API-ключа и подмены ответов.

## Быстрый запуск 

Нужен JDK 21 или новее.

```powershell
.\gradlew.bat playwrightInstall
.\gradlew.bat clean test
.\gradlew.bat allureServe
```

`test` запускает **20** сценариев. После завершения, включая падения тестов, автоматически генерируется Allure HTML в `build/reports/allure`. Отчёт открывается через `allureServe`, поскольку Allure загружает данные по HTTP; открытие `index.html` через `file://` может не работать.

Отдельные наборы и отладка:

```powershell
.\gradlew.bat clean apiTest
.\gradlew.bat clean webTest
.\gradlew.bat clean webTest -Pheadless=false
.\gradlew.bat webTest --tests "*EmojiWebTest.searchesByRussianTerm"
.\gradlew.bat traceViewer -Ptrace=build/artifacts/WEB-04/trace.zip
```

Для отдельного чистого прогона используйте `clean`: без него Allure сохраняет результаты предыдущих запусков и может показать их как повторы. Не запускайте задачи `test`, `webTest` и `apiTest` одновременно в одном каталоге результатов. 

## Docker

Нужен запущенный Docker Desktop с Linux Engine и Compose.

```powershell
docker compose build
docker compose run --rm tests
```

Только REST или только веб:

```powershell
docker compose run --rm tests clean apiTest
docker compose run --rm tests clean webTest
```

Контейнер экспортирует каждый прогон в отдельную папку `reports/docker/<UTC-время>/`: `reports/allure`, `allure-results`, `artifacts`, `test-results`. Этот каталог находится вне локального `build`, поэтому `gradlew clean` не удаляет Docker-отчёты. Экспорт выполняется также при падении тестов, а ненулевой код Gradle сохраняется. Отчёт контейнерного прогона можно открыть локально:

```powershell
.\gradlew.bat allureServe -PreportDir=reports/docker/<UTC-время>/reports/allure
```

Версия Docker-образа Playwright должна совпадать с `playwrightVersion` в `build.gradle`. Первый build скачивает образ с браузерами и Java-зависимости; повторные используют кеш.

## Что покрыто

Полная матрица: [docs/test-matrix.md](docs/test-matrix.md). Результаты выполненных проверок: [docs/verification.md](docs/verification.md).

Браузерные сценарии: каталог и загрузка изображений, группы Emoji, режимы сетки, поиск на русском, отсутствие результатов, замена запроса, просмотр и закрытие иконки, выбор размера PNG, получение через интерфейс CDN-ссылки с проверкой настоящего PNG.

REST-сценарии: метаданные по ID, русская локализация, варианты иконки, отсутствие ID, неизвестный ID, неподдерживаемая локаль, кириллическое автодополнение, ограничение количества подсказок, недопустимый limit, популярные запросы.

Это 10 браузерных пользовательских сценариев и 10 API-проверок. Отдельные API-проверки не называются полными браузерными E2E-тестами. Сценарий WEB-10 связывает интерфейс с фактическим ответом CDN.

## Какой API используется

Документированный [Icons API](https://developers.icons8.com/docs/icons) требует API-ключ. Без него проверенный endpoint `/publicApi/platforms` возвращает `401`. Бесплатный [Renderer](https://developers.icons8.com/docs/icons-renderer) возвращает изображения, но для API-набора выбран JSON REST.

Проект использует анонимные GET-запросы, обнаруженные в публичном JavaScript сайта:

| Сервис | Endpoint |
| --- | --- |
| `https://api-icons.icons8.com` | `/siteApi/icons/icon`, `/siteApi/icons/icon/{id}/variants` |
| `https://search.icons8.com` | `/api/iconsets/autocomplete/v2` |
| `https://search-app.icons8.com` | `/api/iconsets/popularRequests` |

Это внутренний API фронтенда, доступный без регистрации на момент исследования, а не обещание бесплатного публичного API для сторонних интеграций. Его контракт может измениться. Ключи, пользовательские токены, cookies авторизованных сессий не используются. Изменяющих запросов к сайту нет.

## Allure и структура проекта

Allure отвечает за отчётность; HTTP-запросы отправляет `APIRequestContext` Playwright. Отдельного прикладного API-клиента в проекте нет: общий метод `RestTestBase.getJson` добавляет HTTP-данные в Allure и проверяет общий JSON-конверт.

```text
src/test/java/dev/portfolio/icons8/
  api/IconsRestTest.java       # 10 REST-сценариев
  web/EmojiWebTest.java        # 10 сценариев Chromium
  pages/                      # действия и локаторы интерфейса
  support/                    # изоляция, HTTP, артефакты Allure
  config/TestConfig.java      # настройки окружения
```

В Allure сохраняются шаги, HTTP query/status/headers/body, URL, DOM, консоль, скриншот и trace. Артефакты браузера сохраняются для каждого сценария, включая успешные, также в `build/artifacts/WEB-XX`. Trace можно скачать из Allure и открыть задачей `traceViewer`.

Каждый веб-тест получает отдельные BrowserContext и страницу; каждый REST-тест — новый APIRequestContext. Выполнение последовательное, автоматических повторов нет. Используются ожидания состояния интерфейса вместо фиксированных пауз. Ошибки окружения и ошибки утверждений различаются в отчёте.

## Настройки

Параметры Gradle `-P` имеют приоритет над Java `-D`, затем переменными окружения и значениями по умолчанию.

| Gradle-параметр | Переменная окружения | По умолчанию |
| --- | --- | --- |
| `baseUrl` | `BASE_URL` | `https://icons8.ru` |
| `apiBaseUrl` | `API_BASE_URL` | `https://api-icons.icons8.com` |
| `searchBaseUrl` | `SEARCH_BASE_URL` | `https://search.icons8.com` |
| `popularBaseUrl` | `POPULAR_BASE_URL` | `https://search-app.icons8.com` |
| `headless` | `HEADLESS` | `true` |
| `timeout` | `TIMEOUT` | `20000` мс |
| `navigationTimeout` | `NAVIGATION_TIMEOUT` | `60000` мс |
| `browserChannel` | `BROWSER_CHANNEL` | Chromium из Playwright |

## Особенности живого сайта

- Дождаться появления HTML недостаточно: сетка отмечает готовность атрибутом `data-hydrated`. Без ожидания ранние клики могут потеряться.
- У превью есть два изображения с одинаковым `alt`. Page Object выбирает исходное изображение по семантическому классу, избегая неоднозначности локатора.
- В пустой выдаче показываются рекомендованные карточки. Проверяется сообщение «не найдены», а не нулевое количество всех карточек.
- Скачивание PNG через кнопку предлагает просмотр рекламы. Набор проверяет настройки PNG и рабочую CDN-ссылку; прохождение рекламного ролика и событие браузерного скачивания не покрыты.
- Каталог изменяется: точные общие количества и порядок выдачи не зафиксированы. Для предметных проверок используются существующие иконки Cat `120341` и Dog `120353`.
- Полный прогон требует доступа к Icons8, Maven Central и, при первой установке, CDN Playwright. Сетевые ошибки должны оставаться видны в отчёте.

## Использование нейросети

[docs/ai-workflow.md](docs/ai-workflow.md) описывает постановку задачи, решения и исправления после реальных запусков. Нейросеть помогает создавать и проверять проект; вызовов LLM во время тестов нет. Для запуска не нужны подписка на модель и API-ключ OpenAI. GitHub Actions в первую версию не включён.

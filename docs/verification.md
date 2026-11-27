# Проверка проекта — 25 ноября 2026

## Локальный полный прогон

Команда: `gradlew.bat clean test`.

- Java 21.0.7, Windows, Chromium Playwright 1.58.0.
- Gradle: **BUILD SUCCESSFUL**.
- Allure: **20 passed / 0 failed / 0 broken / 0 skipped**.
- В составе: 10 веб-сценариев и 10 JSON REST-сценариев.
- HTML: `build/reports/allure`.
- Источник счётчиков: `build/reports/allure/widgets/summary.json`.

## Docker

Команды: `docker compose build`, затем `docker compose run --rm tests`.

- Linux-контейнер официального образа `mcr.microsoft.com/playwright/java:v1.58.0-noble`, Java 21.0.9.
- Gradle: **BUILD SUCCESSFUL**; контейнер завершился с кодом 0.
- Allure: **20 passed / 0 failed / 0 broken / 0 skipped**.
- Экспорт: `reports/docker/20261125T103117Z/`.
- HTML: `reports/docker/20261125T103117Z/reports/allure`.
- Проверены сохранение отчёта, сырых результатов и артефактов браузерных тестов на хост.

## Обнаруженный сетевой сбой

Во время предыдущего полного запуска одновременно перестали отвечать Icons8 и Docker Registry: отдельные запросы PowerShell завершались таймаутом, Docker получал TLS handshake timeout. Тот прогон завершился с 14 passed / 6 broken. Все шесть broken связаны с `net::ERR_TIMED_OUT` при открытии страницы.

Его HTML-отчёт сохранён отдельно: `reports/local/network-failure`. После подтверждённого восстановления HTTP 200 выполнены новые полные запуски, приведённые выше. Автоматические повторы и пропуски в код не добавлялись.

## Что остаётся внешним ограничением

Тестируется живой сайт и внутренние REST-эндпоинты его фронтенда. Будущие изменения DOM, контракта или доступности могут привести к падениям. Скачивание через рекламный ролик не покрыто: вместо него проверяется получение правильного PNG по CDN-ссылке, выданной интерфейсом.

# Bank

Учебный MVP банковского REST API на Java и Spring Boot. Приложение позволяет управлять клиентами и счетами, выполнять денежные операции и получать их историю.

## Функциональность

- Создание, просмотр и обновление клиентов, удаление клиентов без счетов.
- Открытие, просмотр и закрытие банковских счетов.
- Пополнение, снятие средств и переводы между счетами.
- История операций с пагинацией.
- Валидация входных данных и централизованная обработка исключений.
- Атомарность денежных операций и пессимистические блокировки при конкурентном доступе.
- Хеширование паролей через BCrypt.

## Стек

Java 21, Spring Boot 4, Spring Web MVC, Spring Data JPA, Hibernate, PostgreSQL, Flyway, Bean Validation, Spring AOP, Gradle, JUnit 5, Mockito, Docker, Docker Compose, GitHub Actions.

Архитектура: Controller -> Service -> Repository. DTO отделены от сущностей, схема базы данных управляется миграциями Flyway. Для денежных расчётов используется BigDecimal.

## Запуск

Для запуска потребуются Java 21 и PostgreSQL либо Docker с Docker Compose.

### Локальный запуск

Создать пустую базу `bank_study` и пользователя с правами на эту базу. Указать параметры подключения в переменных окружения:

```bash
export DB_URL=jdbc:postgresql://localhost:5432/bank_study
export DB_USER=bank_user
export DB_PASSWORD='your_local_password'
./gradlew bootRun
```

Flyway создаст необходимые таблицы автоматически.

### Запуск через Docker

```bash
cp .env.example .env
```

Задать свой локальный пароль PostgreSQL в `.env`, затем выполнить:

```bash
docker build -t bank:local .
docker compose -f compose.yml -f compose.app.yml up -d
```

API доступно по адресу `http://localhost:8080`. Примеры запросов находятся в файле `requests.http`.

Для остановки контейнеров:

```bash
docker compose -f compose.yml -f compose.app.yml down
```

## Основные API-маршруты

| Метод | URL | Операция |
|---|---|---|
| POST | `/clients` | Создать клиента |
| GET | `/clients/{id}` | Получить клиента |
| GET | `/clients/{id}/accounts` | Получить счета клиента |
| POST | `/accounts` | Открыть счёт |
| GET | `/accounts/{id}` | Получить счёт |
| POST | `/accounts/{id}/deposit` | Пополнить счёт |
| POST | `/accounts/{id}/withdraw` | Снять средства |
| POST | `/accounts/{id}/transfer` | Перевести средства |
| GET | `/accounts/{id}/transactions` | Получить историю операций |
| GET | `/transactions/{id}` | Получить данные операции |

## Тестирование и CI/CD

```bash
./gradlew clean test bootJar
```

В проекте предусмотрены модульные и интеграционные тесты, в том числе проверка отката перевода, конкурентных операций и HTTP API. Интеграционные тесты требуют отдельной тестовой PostgreSQL и включаются через `BANK_IT_ENABLED=true` с параметрами `BANK_TEST_DB_URL`, `BANK_TEST_DB_USER`, `BANK_TEST_DB_PASSWORD`.

Конфигурация GitHub Actions предусматривает сборку, тестирование, кеширование Gradle, сохранение JAR-артефакта и публикацию Docker-образа в GHCR после успешной проверки ветки `main`. Конфигурация подготовлена; фактический запуск CI/CD необходимо проверить в репозитории. Подробнее в [CI_CD.md](CI_CD.md).

## Статус проекта

Учебный MVP. Хеширование паролей реализовано, но аутентификация и авторизация пока отсутствуют. Планируется добавить Spring Security, идемпотентность операций и аудит. Проект предназначен для локального запуска с тестовыми данными, а не для эксплуатации в реальной банковской системе.


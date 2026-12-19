# CI/CD проекта Bank

## Что изменено

Основная архитектура — по слоям. DTO теперь дополнительно разделены по предметной области:

- dto/client — запросы и ответы клиента.
- dto/account — создание/изменение счёта, суммы, переводы и ответы на операции.
- dto/transaction — ответ истории операций.
- dto/common — общий PageResponse для пагинации.

HTTP API, бизнес-логика и SQL-миграция не изменены.

## Как работает pipeline

Файл: .github/workflows/ci-cd.yml.

Один workflow содержит две последовательные задачи, чтобы не повторять CI:

1. CI (push, pull request, ручной запуск):
   - GitHub Actions берёт исходники конкретного commit.
   - На ubuntu-latest настраивает Java 21.
   - Поднимает временный PostgreSQL 17 со своей пустой БД.
   - Включает интеграционные тесты переменной BANK_IT_ENABLED.
   - Выполняет ./gradlew --no-daemon clean test bootJar.
   - Сохраняет отчёты тестов и исполняемый bank.jar в Artifacts.
2. CD (после успешной CI только при push или ручном запуске из main):
   - Dockerfile собирает проект в JAR на JDK 21 (первый этап).
   - В итоговый Docker-образ копирует JAR и оставляет только JRE 21.
   - Образ работает под непривилегированным пользователем.
   - Buildx создаёт образ для linux/amd64 и linux/arm64 (в том числе для Mac M-серии).
   - GHCR получает теги latest и sha-<полный SHA коммита>.

GitHub Actions → CI зелёная? → CD → GHCR → docker compose pull/up на компьютере.

CD здесь означает Continuous Delivery: автоматическая доставка образа в Registry.
Автоматического развёртывания на удалённый сервер нет: сервер не задан, и приложение
ещё не защищено авторизацией. Развёртывание образа выполняется вручную локально.

## Что сделать в GitHub

1. Создать новый репозиторий Bank или использовать свой существующий, сохранив
   исходную версию проекта отдельно.
2. Отследить через Git именно содержимое папки Bank, включая .github/workflows.
   Проверьте git status, убедитесь, что реального пароля и .env нет в коммите.
3. Сделать push в ветку main.
4. Открыть вкладку Actions. Найти Bank CI-CD, затем jobs ci и cd.
5. Если обе задачи зелёные, откройте Packages репозитория/профиля. Образ:
   ghcr.io/<имя-владельца-в-нижнем-регистре>/<имя-репозитория-в-нижнем-регистре>:latest.

Для публикации используется автоматически предоставленный GitHub Actions
GITHUB_TOKEN с permissions packages: write. Отдельный токен в репозиторий
добавлять не нужно. Если организация запрещает публикацию пакетов, требуется
разрешение администратора. Для скачивания приватного образа потребуется
авторизоваться в GHCR с разрешением на чтение пакета.
Видимость пакета управляется отдельно; локальная учебная версия API не пригодна
для публичного развёртывания.

## Запустить всё локально без GitHub

Остановите другие программы, занимающие порты 5432 и 8080, либо используйте
отдельный внешний порт приложения через APP_PORT и при необходимости
измените внешний порт PostgreSQL в compose.yml.

Из корня проекта:

```bash
cp .env.example .env
```

Задайте собственный локальный DB_PASSWORD в .env. Этот файл игнорируется Git.
DB_NAME и DB_USER должны совпадать с уже существующим Docker volume.
Далее:

```bash
docker build -t bank:local .
docker compose -f compose.yml -f compose.app.yml up -d
docker compose -f compose.yml -f compose.app.yml ps
docker compose -f compose.yml -f compose.app.yml logs -f app
```

После запуска выполняйте requests.http на http://localhost:8080
(или на порту APP_PORT). Flyway сам создаст таблицы внутри базы.
Оба контейнера общаются через внутреннюю сеть Compose; DB_URL у приложения
указывает на хост db, а не localhost.

Чтобы остановить приложение и базу, сохранив данные:

```bash
docker compose -f compose.yml -f compose.app.yml down
```

НЕ добавляйте -v, если нужно сохранить базу.

## Запустить опубликованный образ из GHCR

Нужно иметь compose.yml, compose.app.yml и локальный .env с паролем.
Если образ приватный, пройдите docker login ghcr.io с разрешением на чтение
пакета (секрет не хранить в проекте).

Пример для репозитория hytorovich/Bank (если такое имя действительно выбрано):

```bash
export BANK_IMAGE=ghcr.io/hytorovich/bank:latest
docker compose -f compose.yml -f compose.app.yml pull
docker compose -f compose.yml -f compose.app.yml up -d
```

Для воспроизводимого запуска можно вместо latest выбрать конкретный тег
sha-<полный SHA> из GitHub Packages.

## Какие файлы изучать

| Файл | Назначение |
|---|---|
| build.gradle | Сборка, зависимости, тесты, имя JAR |
| Dockerfile | Два этапа: build на JDK и runtime на JRE |
| .dockerignore | Исключает локальные данные и результаты сборки из контекста |
| compose.yml | PostgreSQL, volume, healthcheck, порт |
| compose.app.yml | Контейнер Bank, внутреннее подключение к PostgreSQL |
| .github/workflows/ci-cd.yml | Проверки, сборка, публикация в GHCR |
| .env.example | Пример конфигурации для локального запуска |
| TEST_RESULTS.md | Что проверено в данной версии |

Официальные инструкции:
- [GitHub: публикация Docker-образов](https://docs.github.com/en/actions/tutorials/publish-packages/publish-docker-images).
- [Docker: мультиплатформенные образы в GitHub Actions](https://docs.docker.com/build/ci/github-actions/multi-platform/).

Полноценный Spring Security и идемпотентность оставлены на следующие этапы.

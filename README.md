# Учёт заявок сотрудников

Веб-приложение: REST API + HTML-интерфейс (Thymeleaf).  Тестовое задание — приложение для учёта заявок сотрудников с бизнес-процессом, отчётностью и оптимизацией под 1М+ записей.

## Что нужно поставить перед запуском

1. **JDK 17+**
2. **PostgreSQL** — например, через Docker:
   ```
   docker run --name request-tracker-db -e POSTGRES_PASSWORD=postgres -e POSTGRES_DB=request_tracker -p 5432:5432 -d postgres:16
   ```
   По умолчанию название бд `request_tracker`, логин\пароль - `postgres`\\`postgres` (изменить в `src/main/resources/application.yml`).

## Как всё связано

1. `application.yml` — настройки подключения к БД
2. При старте Hibernate сам создаёт таблицы по классам в `domain/` (`ddl-auto: update`) — руками ничего создавать не нужно
3. `RequestTrackerApplication` поднимает Spring-контекст (веб-сервер на 8080, все `@Service`/`@Repository`/`@Controller`)

## Запуск в обычном (рабочем) режиме

```
mvn spring-boot:run
```
или в IDEA — Run на `RequestTrackerApplication`.

После старта:
- **Веб-интерфейс:** http://localhost:8080/requests
- **Swagger UI (REST API):** http://localhost:8080/swagger-ui.html

В этом режиме сидер тестовых данных не активен — можно сразу создавать заявки через форму или API, как в реальной эксплуатации.

## Заполнение тестовыми данными (для замера производительности)

Это отдельный режим запуска, не часть обычной работы приложения

```
mvn spring-boot:run -Dspring-boot.run.profiles=seed
```

По умолчанию создаёт 1000 сотрудников и 1 000 000 заявок и завершает процесс. Можно передать свои числа:
```
mvn spring-boot:run -Dspring-boot.run.profiles=seed -Dspring-boot.run.arguments="2000 500000"
```

После заполнения — целевой запрос из задания для `EXPLAIN ANALYZE`:
```sql
SELECT * FROM requests
WHERE executor_id = <id> AND status = 'IN_PROGRESS' AND due_date < now()
ORDER BY due_date;
```
Замер делается дважды: без индекса (временно закомментировать `@Index` в `Request.java`, пересоздать таблицу) и с ним — сравнение времени и планов запроса описано в отчёте по оптимизации.

## Как пользоваться веб-интерфейсом

- `/requests` — список заявок, фильтры по статусу/исполнителю/подразделению/просрочке, пагинация
- `/requests/new` — создание заявки
- `/reports` — статистика по статусам, просрочке, выполненным заявкам по исполнителям

REST API (для интеграций/автоматизации) дублирует ту же логику под `/api/requests`, `/api/reports`, `/api/employees` — описание всех эндпоинтов в Swagger UI.

## Бизнес-процесс

Заявка проходит статусы `NEW → IN_PROGRESS → DONE` строго по порядку, на один шаг за раз (`RequestStatus.canTransitionTo`). Прыжок `NEW → DONE` запрещён.

## Структура БД и нормализация

- `departments`, `positions` — отдельные таблицы, а не строки внутри `employees`: исключает дублирование текста, название меняется в одном месте
- `employees` ссылается на них по FK (department_id, position_id)
- `requests` ссылается на `employees` дважды — как `author_id` и `executor_id`
- Составной индекс `(executor_id, status, due_date)` на `requests` — под целевой запрос из задания

## Известные упрощения



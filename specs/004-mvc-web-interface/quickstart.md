# Швидкий запуск і перевірка

## Передумови

- JDK 21 і Maven доступні в `PATH`.
- Команди виконуються з кореня репозиторію.
- Порт `8080` вільний.

## Збирання та запуск

```powershell
mvn test
mvn package
mvn exec:java
```

Очікується успішне завершення тестів і запуск локального сервера без консольного введення. Відкрийте <http://localhost:8080/>: сторінка має показати таблицю `id`/`topic`, форму та повідомлення; для нової порожньої бази показується «Занять ще немає». Файли сторінки завантажуються з classpath-ресурсів `src/main/resources/public`. База зберігається у `target/languageschool.db`.

Залиште сервер запущеним. В іншому PowerShell-вікні можна виконати приклади нижче. Для коректного запуску використовувати PowerShell 7 або Windows PowerShell з `Invoke-RestMethod`.

## Перевірка CRUD API

### Читання

```powershell
Invoke-RestMethod -Uri 'http://localhost:8080/api/languageschool' -Method Get
```

Очікується `200 OK` і JSON-об’єкт зі списком `lessons`. На порожній базі список порожній.

### Додавання

```powershell
$body = @{ id = 1; topic = 'Знайомство' } | ConvertTo-Json
Invoke-RestMethod -Uri 'http://localhost:8080/api/languageschool' -Method Post -ContentType 'application/json; charset=utf-8' -Body ([System.Text.Encoding]::UTF8.GetBytes($body))
```

Очікується `201 Created` з українським повідомленням і створеним заняттям. Сторінка після відповіді перечитує список і показує рядок.

### Виправлення

```powershell
$body = @{ id = 1; topic = 'Привітання' } | ConvertTo-Json
Invoke-RestMethod -Uri 'http://localhost:8080/api/languageschool/1' -Method Put -ContentType 'application/json; charset=utf-8' -Body ([System.Text.Encoding]::UTF8.GetBytes($body))
```

Очікується `200 OK`, те саме `id` і оновлена тема. Відправлення тіла з іншим `id` має завершитися `400 Bad Request`, не змінивши список.

### Видалення

```powershell
Invoke-RestMethod -Uri 'http://localhost:8080/api/languageschool/1' -Method Delete
```

Очікується `200 OK`; зникає лише заняття з `id=1`. Повторне видалення має повернути `404 Not Found`.

## Перевірка відмов і персистентності

- Додайте заняття з порожньою темою або повторним `id`: очікуйте `400`; БД і таблиця не змінюються.
- Оновіть/видаліть неіснуюче заняття: очікуйте `404`.
- Перевірте, що повідомлення про відмову відображається червоним, а наявні рядки не змінюються.
- Перезапустіть сервер після успішного додавання: заняття має залишитися у SQLite та з’явитися після `GET`.
- Запустіть другий екземпляр на порту 8080: він має повідомити про зайнятий порт у консолі й завершитися.

Автоматизована перевірка: `mvn test` покриває модель, persistence, controller/view і HTTP-маршрути; `mvn package` підтверджує повну збірку.

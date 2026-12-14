# Tasks: Збереження занять через Maven, SQLite і Guice

**Вхідні дані**: плани й проєктні документи з `/specs/003-maven-guice-sqlite/`

**Передумови**: `plan.md`, `spec.md`, `research.md`, `data-model.md`, `contracts/demo-output.md`

**Тестування**: використовувати JUnit Jupiter і Surefire; перевірки мають покривати збереження, читання, транзакційність, HTML та MVP-сценарій.

**Рішення щодо неповного чекліста**: у неінтерактивному режимі обрано рекомендований варіант продовжити реалізацію, попри 40 незавершених запитань у `checklists/requirements.md`; уточнення специфікації не блокують реалізацію, оскільки ключові рішення зафіксовані в `spec.md` і проєктних документах.

## Phase 1: Setup (Shared Infrastructure)

**Мета**: Підготувати стандартну Maven-структуру та перенести наявний Java-прототип без зміни доменної поведінки.

- [X] T001 Створити стандартну Maven-структуру каталогів `src/main/java` і `src/test/java` у корені проєкту; каталог `target` створюється Maven під час збірки.
- [X] T002 [P] Перемістити наявні класи з кореневого `src/*.java` до `src/main/java/*.java` без зміни пакетів і назв класів.
- [X] T003 Створити `pom.xml` з Maven Compiler Plugin для JDK 21, Exec Maven Plugin і залежностями Guice 7 та Xerial `sqlite-jdbc`.
- [X] T004 Налаштувати в `pom.xml` Exec Maven Plugin для запуску основного класу `LanguageSchoolApp` командою `mvn exec:java`.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Мета**: Налаштувати спільні основи збірки та мінімальні доменні типи для всіх користувацьких сценаріїв.

**⚠️ CRITICAL**: Жодна користувацька історія не може бути реалізована до завершення цієї фази.

- [X] T005 Перевірити, що перенесені наявні класи компілюються стандартною командою Maven у `src/main/java` і не містять SQL; новий SQL реалізувати пізніше лише в `SQLiteLessonPersistence`.
- [X] T006 Додати тестову залежність JUnit Jupiter і налаштування Surefire у `pom.xml`; запуск і виявлення тестів перевірити після додавання тестів та під час фінальної валідації.

**Контрольна точка**: Maven-інфраструктура готова, усі наявні класи мають один незмінний пакет, і подальші історії можуть інтегруватися незалежно.

---

## Phase 3: User Story 1 — Запуск наявного прототипу через Maven (Priority: P1) 🎯 MVP

**Мета**: Зберегти наявні демонстраційні сценарії, порядок кроків і точні україномовні повідомлення під час збірки й запуску через Maven.

**Independent Test**: Виконати `mvn clean package` та `mvn exec:java` із кореня; переконатися, що попередні етапи 1–5 і їхні тексти не змінені й запуск не потребує сервера БД.

### Реалізація для User Story 1

- [X] T008 [US1] Перевірити точний порядок і україномовні виводи наявних сцен у `src/main/java/LanguageSchoolApp.java` без переписування попередніх етапів.
- [X] T010 [P] [US1] Оновити розділ передумов і компіляції/запуску в `README.md` для JDK 21, `mvn clean package` і `mvn exec:java`.
- [X] T011 [US1] Виконати `mvn clean package` і `mvn exec:java` для конфігурації `pom.xml` і класу `src/main/java/LanguageSchoolApp.java`; зафіксувати, що виконано всі попередні кроки прототипу без зовнішнього сервера БД.

**Контрольна точка**: Історія US1 повністю демонструє незмінний консольний сценарій через Maven і є MVP для подальших шарів даних.

---

## Phase 4: User Story 2 — Збереження та читання занять курсу (Priority: P1)

**Мета**: Додати доменну межу збереження, Guice constructor injection і транзакційне збереження повного набору занять у локальний SQLite-файл.

**Independent Test**: Запустити демонстрацію; перевірити `target/languageschool.db`, таблицю `lessons`, наявність усіх ID і тем, повторну заміну без дублікатів та читання через доменний інтерфейс.

### Тести для User Story 2

- [X] T012 [P] [US2] Додати перевірку валідності додатного ID і обов’язкової теми в `src/test/java/LessonTest.java`.
- [X] T013 [P] [US2] Додати перевірку композиції й делегування збереження курсу в `src/test/java/CoursePersistenceTest.java`.
- [X] T014 [P] [US2] Додати інтеграційні перевірки повної заміни SQLite-набору, порожнього набору, повторного запуску та rollback у `src/test/java/SQLiteLessonPersistenceTest.java`.

### Реалізація для User Story 2

- [X] T015 [P] [US2] Додати унікальний додатний `id` та геттери до моделі `Lesson` у `src/main/java/Lesson.java`, зберігши валідну тему та наявну поведінку відеоконференції.
- [X] T016 [P] [US2] Створити доменний інтерфейс `LessonPersistence` із операціями збереження повного набору та читання в `src/main/java/LessonPersistence.java`.
- [X] T017 [US2] Змінити `Course` у `src/main/java/Course.java`, додавши `@Inject`-конструктор, незмінне поле `LessonPersistence` і методи збереження/отримання занять.
- [X] T018 [US2] Створити `SQLiteLessonPersistence` у `src/main/java/SQLiteLessonPersistence.java`; використати надане JDBC-з’єднання до `target/languageschool.db`, створити таблицю `lessons` і реалізувати читання, не закриваючи передане з’єднання.
- [X] T019 [US2] Реалізувати транзакційну повну заміну набору в `SQLiteLessonPersistence`: видалити поточні рядки, пакетно вставити поточний курс і відкотити зміну при помилці.
- [X] T020 [US2] Додати зрозумілі українські повідомлення про помилки з’єднання, запису й читання в `src/main/java/SQLiteLessonPersistence.java`, не повертаючи порожній набор замість помилки читання.
- [X] T021 [US2] Створити Guice-модуль `LanguageSchoolModule` у `src/main/java/LanguageSchoolModule.java`, прив’язавши `LessonPersistence` до `SQLiteLessonPersistence` і надавши одне спільне JDBC-з’єднання на запуск.
- [X] T022 [US2] Змінити створення `Course` у `src/main/java/LanguageSchoolApp.java` так, щоб Guice `Injector` створював курс замість прямого `new`; точка композиції застосунку має отримати, володіти й закрити спільне JDBC-з’єднання після сценарію.
- [X] T023 [US2] Доповнити демонстраційний сценарій у `src/main/java/LanguageSchoolApp.java` призначенням ідентифікаторів заняттям, збереженням повного набору та читанням даних через інтерфейс після попередніх етапів.

**Контрольна точка**: US2 самостійно зберігає і повторно читає точний набір занять курсу, а помилки й rollback зберігають попередній стан.

---

## Phase 5: User Story 3 — Перегляд збережених занять у статичній сторінці (Priority: P2)

**Мета**: Створити атомарну статичну HTML-таблицю зі значеннями, прочитаними з SQLite через persistence-інтерфейс.

**Independent Test**: Запустити застосунок і перевірити `target/lessons.html`: UTF-8, `lang="uk"`, заголовки «Ідентифікатор» і «Тема», один рядок на кожне прочитане заняття або порожній `tbody`.

### Тести для User Story 3

- [X] T024 [P] [US3] Додати перевірку HTML-escaping, UTF-8, `lang="uk"` і заголовків таблиці у `src/test/java/StaticLessonsPageTest.java`.
- [X] T025 [P] [US3] Додати перевірку порожнього набору та відсутності часткового HTML-файлу у `src/test/java/StaticLessonsPageTest.java`.

### Реалізація для User Story 3

- [X] T026 [US3] Створити `StaticLessonsPage` у `src/main/java/StaticLessonsPage.java` для повного самодостатнього HTML-документа з таблицею і заголовками.
- [X] T027 [US3] Реалізувати екранування тем у `StaticLessonsPage` і стабільне кодування UTF-8 для `target/lessons.html`.
- [X] T028 [US3] Записати повний UTF-8 документ у тимчасовий файл у тому самому каталозі й атомарно перемістити його в `target/lessons.html`; прибирати тимчасовий файл. Якщо атомарне переміщення недоступне, повідомити про помилку без неатомарної заміни й не позначати публікацію успішною.
- [X] T029 [US3] Інтегрувати читання занять і створення сторінки у `src/main/java/LanguageSchoolApp.java` після успішного сценарію збереження та читання.
- [X] T030 [US3] Обробити помилку читання або публікації українською у `src/main/java/LanguageSchoolApp.java`, не створюючи сторінку успіху після невдалої операції.

**Контрольна точка**: US3 самостійно перетворює прочитані дані в цілісний HTML-артефакт і коректно показує порожній набір.

---

## Phase N: Polish & Cross-Cutting Concerns

**Мета**: Завершити документацію, UML-потік, перевірки повторного запуску та остаточну валідацію.

- [X] T031 [P] Доповнити розділ README, створений у T010, описом SQLite/Guice та точними шляхами `target/languageschool.db` і `target/lessons.html`; не дублювати команди Maven із T010.
- [X] T032 [P] Оновити композицію, LessonPersistence і SQLite-залежності в `docs/class.mmd`.
- [X] T033 [P] Оновити повний потік Guice, збереження, читання й атомарної HTML-публікації в `docs/sequence.mmd`.
- [X] T034 [P] Перевірити відповідність українській мові специфікації, README та доданих пояснювальних коментарів; перевірити наявність SQL лише в persistence-сервісі й створення `Course` через Guice `Injector`; зафіксувати відхилення для усунення до фінальної перевірки.
- [X] T035 Перевірити повторний запуск для `target/languageschool.db` і `target/lessons.html`: кількість рядків не збільшується, порожній набір видаляє попередні записи, а HTML перестає містити застарілі рядки.
- [X] T036 Виконати повну валідацію згідно з `specs/003-maven-guice-sqlite/quickstart.md`: `mvn test`, `mvn clean package`, `mvn exec:java` і перевірити обидва артефакти в `target`.

---

## Dependencies & Execution Order

### Dependencies of Phases

- **Phase 1 (Setup)**: немає залежностей; можна почати одразу.
- **Phase 2 (Foundational)**: залежить від завершення Phase 1; блокує всі користувацькі історії.
- **Phase 3 (US1)**: залежить від Foundation і є MVP; може перевіряти консольну поведінку до persistence-функцій.
- **Phase 4 (US2)**: залежить від Foundation і успішної Maven-збірки US1.
- **Phase 5 (US3)**: залежить від успішного читання даних US2.
- **Phase N (Polish)**: залежить від усіх обраних користувацьких історій.

### User Story Dependencies

- **User Story 1 (P1)**: не має залежності від persistence або HTML.
- **User Story 2 (P1)**: залежить від Foundation і успішного завершення US1 (Maven-збірки та запуску); використовується як джерело даних для US3.
- **User Story 3 (P2)**: залежить від US2 для достовірного читання SQLite-набору.

### Within Each User Story

- Тести записуються й перевіряються до відповідної реалізації.
- Моделі й доменний контракт передують persistence-реалізації.
- Persistence і Guice wiring передують інтеграції сценарію.
- Читання даних передує формуванню HTML.
- Завершена історія перевіряється окремо перед переходом до наступної.

---

## Parallel Opportunities

- У Phase 1 паралельно можна переміщувати різні існуючі Java-файли до `src/main/java`.
- У Phase 2 перевірки структури й тестового каркаса можна виконувати паралельно після створення POM.
- У US1 паралельні README та Maven-конфігурація торкаються різних файлів.
- У US2 моделі `Lesson`, `LessonPersistence`, клас тестів моделі й клас тестів курсу можуть розроблятися окремо.
- У US3 HTML-тести й реалізація сторінки можуть розділятися після узгодження класного контракту.
- Документація й UML у Phase N можуть оновлюватися паралельно після стабілізації коду.

## Parallel Example: User Story 2

```text
T012 LessonTest у src/test/java
T013 CoursePersistenceTest у src/test/java
T014 SQLiteLessonPersistenceTest у src/test/java
T015 Lesson у src/main/java
T016 LessonPersistence у src/main/java
T021 LanguageSchoolModule у src/main/java
```

## Parallel Example: User Story 3

```text
T024 StaticLessonsPageTest для escaping і metadata
T025 StaticLessonsPageTest для порожнього набору й partial output
T026 StaticLessonsPage у src/main/java
T032 docs/class.mmd
T033 docs/sequence.mmd
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Завершити Phase 1: Setup.
2. Завершити Phase 2: Foundational.
3. Завершити Phase 3: User Story 1.
4. Зупинитися й перевірити Maven-збірку та незмінний консольний сценарій.
5. Лише після успіху перейти до persistence-історії.

### Incremental Delivery

1. Завершити Setup і Foundational.
2. Додати US1 і перевірити наявну поведінку.
3. Додати US2 і перевірити SQLite, читання й rollback.
4. Додати US3 і перевірити статичний HTML-артефакт.
5. Завершити UML, README й повну перевірку.

### Parallel Team Strategy

1. Команда спільно завершує Setup і Foundational.
2. Після Foundation: розробник US1 перевіряє Maven-контракт, розробник US2 — persistence/Guice, розробник US3 — HTML.
3. US3 інтегрується після стабілізації DOMAIN/read contract з US2.

---

## Notes

- Завдання `[P]` виконуються без очікування інших задач у тому самому робочому наборі, якщо змінюють різні файли.
- Завдання користувацьких історій мають мітки `[US1]`, `[US2]` або `[US3]`; Setup, Foundation і Polish їх не мають.
- Усі шляхи в описах відносні до кореня репозиторію.
- SQL має залишатися лише в `SQLiteLessonPersistence`.
- Реалізація повинна зберігати наявні класи й українські консольні повідомлення без зміни пакетів.

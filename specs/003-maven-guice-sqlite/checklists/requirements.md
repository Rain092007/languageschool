# Specification Quality Checklist: Збереження занять через Maven, SQLite і Guice

**Purpose**: Перевірити повноту та якість специфікації перед переходом до планування
**Created**: 2026-12-14
**Feature**: [spec.md](../spec.md)

## Content Quality

- [x] No implementation details (languages, frameworks, APIs)
- [x] Focused on user value and business needs
- [x] Written for non-technical stakeholders
- [x] All mandatory sections completed

## Requirement Completeness

- [x] No [NEEDS CLARIFICATION] markers remain
- [x] Requirements are testable and unambiguous
- [x] Success criteria are measurable
- [x] Success criteria are technology-agnostic (no implementation details)
- [x] All acceptance scenarios are defined
- [x] Edge cases are identified
- [x] Scope is clearly bounded
- [x] Dependencies and assumptions identified

## Feature Readiness

- [x] All functional requirements have clear acceptance criteria
- [x] User scenarios cover primary flows
- [x] Feature meets measurable outcomes defined in Success Criteria
- [x] No implementation details leak into specification

## Notes

- Явно задані користувачем технологічні та архітектурні обмеження (Maven, SQLite, Google Guice, constructor injection, `target` і файли UML) зафіксовані як критерії приймання; інших деталей реалізації специфікація не нав’язує.
- Специфікація не містить маркерів уточнення; рішення щодо імені й розташування локальних артефактів визначені в Assumptions.
- Перевірено, що специфікація описує лише нову задачу `003`; артефакти задачі `002` не редагувалися.

## Requirement Completeness

- [ ] CHK001 - Чи визначено повний список обов’язкових змін для переходу на Maven, включно зі структурою каталогів, назвою артефакту та точкою запуску? [Completeness, Spec §FR-001]
- [ ] CHK002 - Чи задокументовано всі вимоги до збереження наявних пакетів, класів, сценаріїв і текстів консольних повідомлень під час міграції? [Completeness, Spec §FR-002]
- [ ] CHK003 - Чи повністю описано вимоги до складу предметної моделі, зокрема власництво курсу над заняттями та композицію `Course *-- Lesson`? [Completeness, Spec §FR-003]
- [ ] CHK004 - Чи окреслено вимоги до кожного обов’язкового артефакту застосунку: POM, БД, HTML, README та UML-діаграм? [Completeness, Spec §FR-001, FR-011–FR-013]
- [ ] CHK005 - Чи зафіксовано вимоги до життєвого циклу з’єднання з SQLite, зокрема створення, використання та завершення? [Gap]

## Requirement Clarity

- [ ] CHK006 - Чи однозначно визначено, які саме наявні повідомлення і тексти вважаються незмінними та як перевіряється їхня незмінність? [Clarity, Spec §FR-002]
- [ ] CHK007 - Чи точність числового ідентифікатора Lesson достатньо конкретизована для моделі та для схеми БД? [Clarity, Spec §FR-017]
- [ ] CHK008 - Чи однозначно описано взаємодію доменного інтерфейсу збереження з повним набором занять курсу без розкриття SQL/JDBC? [Clarity, Spec §FR-005–FR-006]
- [ ] CHK009 - Чи чітко визначено зміст «зрозумілого українського повідомлення» про помилку достатньо для об’єктивного огляду вимог? [Ambiguity, Spec §FR-014]
- [ ] CHK010 - Чи однозначно визначено формат і розташування статичного HTML-документа, включно з кодуванням і кореневим атрибутом мови? [Clarity, Spec §FR-019]

## Requirement Consistency

- [ ] CHK011 - Чи узгоджуються вимоги до місця збереження БД і сторінки у специфікації, плані, contract-документі та quickstart-посібнику? [Consistency, Spec §FR-004, FR-010]
- [ ] CHK012 - Чи узгоджено вимоги до constructor injection у `Course` із рішеннями про модуль Guice, прив’язку інтерфейсу та створення `Injector`? [Consistency, Spec §FR-006–FR-009]
- [ ] CHK013 - Чи узгоджені вимоги до ізоляції SQL із описом відповідальності предметних і persistence-класів? [Consistency, Spec §FR-005, FR-016]
- [ ] CHK014 - Чи узгоджуються вимоги до атомарного запису БД і HTML-артефакту щодо того, що невдалу операцію не слід подавати як успіх? [Consistency, Spec §FR-018, FR-020]
- [ ] CHK015 - Чи узгоджено модель «одного поточного набору курсу» з відсутністю `course_id` та вимогами заміни повного набору? [Consistency, Spec §Key Entities, FR-018]

## Acceptance Criteria Quality

- [ ] CHK016 - Чи можна виміряти успіх усіх задокументованих Maven-команд збірки й запуску без ручних SQL-кроків? [Acceptance Criteria, Spec §SC-001]
- [ ] CHK017 - Чи містить критерій приймання однозначну перевірку повного збігу 100% ідентифікаторів і тем із курсом? [Measurability, Spec §SC-002]
- [ ] CHK018 - Чи вимога до незмінності попередніх демонстраційних кроків має об’єктивно порівнюваний набір очікуваних повідомлень? [Measurability, Spec §SC-004]
- [ ] CHK019 - Чи містить критерій приймання конкретну перевірку кількості рядків HTML для ненульового і порожнього набору? [Acceptance Criteria, Spec §SC-003]
- [ ] CHK020 - Чи можна об’єктивно перевірити наявність усіх переходів у двох UML-діаграмах за списком обов’язкових елементів? [Measurability, Spec §SC-006]

## Scenario Coverage

- [ ] CHK021 - Чи визначено вимоги до основного успішного сценарію від конфігурації Guice до створення HTML-сторінки? [Coverage, Spec §User Story 1–3]
- [ ] CHK022 - Чи описано вимоги до повторного запуску з тим самим набором занять та запобігання дублікатам і застарілим рядкам? [Coverage, Spec §Edge Cases, FR-018]
- [ ] CHK023 - Чи визначено вимоги до порожнього набору занять і видалення попереднього ненульового набору з БД? [Coverage, Spec §Edge Cases, FR-015, FR-018]
- [ ] CHK024 - Чи охоплено сценарій недоступної БД або з’єднання окремо від коректного порожнього набору даних? [Coverage, Exception Flow, Spec §Edge Cases]
- [ ] CHK025 - Чи описано вимоги до невдалого створення сторінки окремо від невдалого збереження і читання? [Coverage, Exception Flow, Spec §FR-020]

## Edge Case Coverage

- [ ] CHK026 - Чи чітко визначено поведінку вимоги до теми, що містить символи з особливим значенням в HTML? [Edge Cases, Spec §Edge Cases, FR-019]
- [ ] CHK027 - Чи задано вимоги до конфігурації без переданого Course-сервісу й заборони прихованого обходу або створення реалізації всередині предметного класу? [Edge Cases, Spec §Edge Cases, FR-006–FR-009]
- [ ] CHK028 - Чи визначено очікувану поведінку під час очищення каталогу `target` до наступного запуску? [Edge Cases, Spec §Edge Cases]
- [ ] CHK029 - Чи охоплено rollback частково виконаної транзакції та збереження попереднього знімка БД після помилки? [Edge Cases, Spec §FR-018]
- [ ] CHK030 - Чи описано поведінку при відсутності або неуспішній роботі атомарного переміщення тимчасового HTML-файлу? [Edge Cases, Spec §FR-020, research.md §5]

## Non-Functional and Documentation Requirements

- [ ] CHK031 - Чи вимоги до локальної роботи не допускають окремого сервера БД, мережі чи інших зовнішніх процесів? [Non-Functional, Spec §FR-004]
- [ ] CHK032 - Чи вимоги до мови документації й пояснювальних повідомлень узгоджені з конституцією та спеціальними вимогами до української мови? [Consistency, Spec §FR-016]
- [ ] CHK033 - Чи конкретизовано обов’язковий вміст README щодо опису, Maven-команд і точного шляху до HTML? [Completeness, Spec §FR-011]
- [ ] CHK034 - Чи достатньо окреслено вимоги до текстового формату UML і необхідного вмісту обох діаграм для відтворюваної перевірки? [Completeness, Spec §FR-012–FR-013]
- [ ] CHK035 - Чи зафіксовано вимоги до відтворюваності перевірок у Maven і локальному SQLite-файлі без зовнішніх даних чи сервісів? [Non-Functional, Spec §Success Criteria, Quickstart]

## Dependencies, Assumptions, and Ambiguities

- [ ] CHK036 - Чи підтверджено, що припущення про JDK 21, Maven, пакетну структуру демонстраційних занять і джерело їхніх ідентифікаторів є достатніми для реалізації без нових уточнень? [Assumption, Spec §Assumptions]
- [ ] CHK037 - Чи явно встановлено межу функції щодо відсутності мережевих інтеграцій, сервера БД та нових інтерактивних сценаріїв? [Scope, Spec §FR-001, Assumptions]
- [ ] CHK038 - Чи однозначно розмежовано обов’язкові вимоги поточної задачі `003` від артефактів попередньої задачі `002`? [Scope, Spec §Assumptions]
- [ ] CHK039 - Чи зафіковано точну відповідальність кожного з компонентів: `Course`, `Lesson`, persistence-контракту, SQLite-сервісу та HTML-генератора? [Completeness, Spec §Key Entities]
- [ ] CHK040 - Чи в вимогах визначено, які зовнішні залежності мають бути точними версіями в POM, а які залишено сумісними в межах обраного стека? [Dependency, research.md §Невирішені питання]

# Доменна модель Java-прототипу

Документ узгоджено з `docs/class.mmd`, `docs/sequence.mmd`, `docs/state.mmd`, `docs/usecase.puml` і CRC-картками в `docs/crc.xlsx`.

## Сутності

| Клас/інтерфейс | Поля | Методи/поведінка | Відповідальність |
|---|---|---|---|
| `Participant` | `String name` | абстрактний `getRoleName()`, фінальний `getDisplayName()` | Спільне ім’я й відображення ролі учасника. |
| `Learner` | успадковане `name`; рівень через `ILanguageLevel` | `takeInitialLevelTest()`, `takeFinalLevelTest()`, `getLevel()`, `setLevel()` | Початкове й підсумкове тестування, читання й зміна рівня. |
| `Teacher` | успадковане `name`; рівень через `ILanguageLevel` | `conductLesson(Lesson)`, `checkHomework()`, `getRoleName()` | Проведення заняття та перевірка домашнього завдання. |
| `Methodologist` | успадковане `name`; рівень через `ILanguageLevel` | `formGroupByLevel(Learner)`, `getRoleName()` | Зарахування слухача до відповідного курсу за рівнем. |
| `ILanguageLevel` | немає | `getLevel()`, `setLevel(String)` | Контракт читання й зміни рівня для ролей. |
| `Course` | `String title`, `String level` | `addLesson(Lesson)`, `addLearner(Learner)` | Власник занять і склад слухачів демо-групи. |
| `Lesson` | `String topic`; `VideoConferenceService` | конструктор із сервісом, setter, `conduct()` | Проведення заняття й запуск імітації відеозустрічі. |
| `VideoConferenceService` | немає | `startConference()`, `startConference(String)` | Локальне консольне повідомлення про відеоконференцію. |
| `LanguageSchoolApp` | немає | `main(String[])` | Координування одного детермінованого демо-сценарію. |

## Канонічні значення й стан

- Невизначений рівень представлений `null` до початкового тестування.
- Допустимі коди: `A1`, `A2`, `B1`, `B2`, `C1`, `C2`.
- Початкове тестування слухача завжди встановлює `A2`.
- Демо-курс завжди має рівень `A2`.
- Підсумкове тестування друкує успішний результат і не змінює поточний рівень.

## Правила зарахування

1. Не зараховувати, якщо рівень слухача невизначений.
2. Не зараховувати, якщо рівень слухача й курсу відрізняються.
3. Не додавати той самий об’єкт слухача повторно.
4. Додавання лише змінює фактичний склад курсу; окрему сутність групи створювати не потрібно.

## Зв’язки

- `Learner`, `Teacher`, `Methodologist` успадковують `Participant`.
- Усі три ролі реалізують `ILanguageLevel`.
- `Course` володіє `Lesson` композиційним зв’язком.
- `Course` агрегує слухачів.
- `Methodologist` координує `Learner` і `Course`.
- `Teacher` проводить `Lesson`.
- `Lesson` отримує `VideoConferenceService` через конструктор або setter.

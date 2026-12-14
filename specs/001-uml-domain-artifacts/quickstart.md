# Швидкий посібник перевірки

Цей посібник розрізняє перевірки планового етапу, доступні зараз, і перевірки п’яти артефактів після їх реалізації. На момент підготовки плану в репозиторії немає `docs/`, застосунку, тестового каркасу чи конфігурації збірки. Наявність PlantUML/Mermaid-парсерів або табличного редактора не підтверджена.

## Передумови

- Репозиторій доступний локально у `C:\Users\ASUS\languageschool`.
- Команда `python .specify/scripts/python/setup_plan.py --json` уже була успішно виконана для отримання шляхів feature; її повторний запуск — необов’язковий setup-перевірочний крок.
- Для читання/перевірки шляхів доступний PowerShell у середовищі розробки.
- Для синтаксичної перевірки доступні PlantUML і Mermaid парсери Kroki за адресами `https://kroki.io/plantuml/svg` та `https://kroki.io/mermaid/svg`; кожен файл перевіряється POST-запитом з його текстом, очікуваний статус — HTTP 200.
- Для перегляду `crc.xlsx` потрібен сумісний табличний редактор; конкретна програма наразі не визначена.

## Перевірки, доступні зараз (плановий етап)

З кореня репозиторію перевірити, що налаштовані шляхи feature існують:

```powershell
python .specify/scripts/python/setup_plan.py --json
Test-Path .\specs\001-uml-domain-artifacts\spec.md
Test-Path .\specs\001-uml-domain-artifacts\plan.md
Test-Path .\specs\001-uml-domain-artifacts\research.md
Test-Path .\specs\001-uml-domain-artifacts\data-model.md
Test-Path .\specs\001-uml-domain-artifacts\quickstart.md
```

Очікувано: setup виводить JSON із гілкою `001-uml-domain-artifacts` та шляхами feature; кожен `Test-Path` повертає `True`. Ці кроки перевіряють лише наявність планових файлів, а не UML/XLSX deliverables.

Перевірити обмеження поточного обсягу та зміни перед завершенням:

```powershell
Test-Path .\docs
git --no-pager status --short
git --no-pager diff -- .\specs\001-uml-domain-artifacts\plan.md .\specs\001-uml-domain-artifacts\research.md .\specs\001-uml-domain-artifacts\data-model.md .\specs\001-uml-domain-artifacts\quickstart.md
```

Зараз `Test-Path .\docs` очікувано повертає `False`. Перегляньте `git status` і diff та підтвердьте, що зміни відповідають узгодженому переліку файлів; не трактуйте будь-який стан робочого дерева як наперед відомий.

## Перевірки після створення артефактів

Після реалізації функції з кореня репозиторію перевірити наявність усіх п’яти файлів:

```powershell
$expected = @(
  '.\docs\usecase.puml',
  '.\docs\class.mmd',
  '.\docs\sequence.mmd',
  '.\docs\state.mmd',
  '.\docs\crc.xlsx'
)
$expected | ForEach-Object { "{0}: {1}" -f $_, (Test-Path -LiteralPath $_) }
```

Очікувано: усі п’ять шляхів повертають `True`. Якщо будь-якого файлу немає, приймання не пройдено.

Звірити зміст вручну з [spec.md](spec.md) і [data-model.md](data-model.md):

- `usecase.puml`: актори Слухач, Викладач і Методист та чотири обов’язкові сценарії.
- `class.mmd`: `Participant.name`, `Course.title`/`level`, `Lesson.topic`; методи `ILanguageLevel.getLevel()`/`setLevel()` у всіх трьох ролях; абстрактний `getRoleName()` і фінальний `getDisplayName()`; зв’язки `Methodologist`—`Learner`/`Course`; усі інші обов’язкові зв’язки/конструкції.
- `sequence.mmd`: перший рядок/діагностична структура `sequenceDiagram`, реальні екземпляри з класної діаграми та щонайменше три окремі бізнес-операції.
- `state.mmd`: початковий і фінальний стани та переходи через початковий тест, навчання/заняття і підсумковий тест.
- `crc.xlsx`: окрема картка для кожного класу класної діаграми, назва класу як заголовок і дві визначені колонки.
- Усі артефакти мають узгоджені назви; відеозустріч не виконує мережевих дій і моделюється локальним повідомленням.

Синтаксис PlantUML і Mermaid перевіряти POST-запитами з текстом діаграм до `https://kroki.io/plantuml/svg` і `https://kroki.io/mermaid/svg` відповідно; успіхом є HTTP 200. XLSX перевірити сумісним редактором або валідатором на повноту карток, точні заголовки колонок і їх відповідність класам діаграми.

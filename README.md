# java-course

Лабораторные работы по дисциплине **«Основы разработки на Java»**.

- GroupId: `java4`
- ArtifactId: `java-course`
- Автор: **Русляков Андрей Юрьевич**, группа **ИС-542**
- Ссылка на GitHub: https://github.com/Andreu2212/Java

## Требования

- JDK 21 или новее
- Maven 3.8 или новее
- Git
- Для сборки PDF-отчётов: [pandoc](https://pandoc.org/installing.html), XeLaTeX (TeX Live / MiKTeX) или [tectonic](https://tectonic-typesetting.github.io/)

## Структура проекта

```text
java-course/
├── pom.xml
├── README.md
├── .gitignore
├── generate_reports.sh
├── templates/
│   └── report.latex
├── reports/
│   └── practice1.md … practice10.md
└── src/
    ├── main/java/java4/
    │   ├── Main.java         # общий запуск всех практик
    │   └── practice1 … practice10
    └── test/java/java4/
        └── practice1 … practice10
```

По мере выполнения добавляются пакеты `practice2` … `practice10` и соответствующие
отчёты `reports/practice2.md` … `reports/practice10.md`.

## Сборка

```bash
mvn clean compile
```

## Запуск

```bash
java -cp target/classes java4.Main
```

Либо собрать исполняемый jar:

```bash
mvn package
java -jar target/java-course-1.0-SNAPSHOT.jar
```

## Тесты

```bash
mvn test
```

Всего 79 тестов: они находятся в `src/test/java/java4/practice1/`,
`practice4/`, `practice8/`, `practice9/` и `practice10/`. Используется JUnit Jupiter
5.10.2. Запуск всех тестов:

```bash
mvn test
```

Запуск только одной практики через аргумент:

```bash
java -cp target/classes java4.Main 5
```

## Отчёты и PDF

Markdown-отчёты лежат в `reports/`. Титульный лист, поля и шрифты задаются
шаблоном `templates/report.latex`; данные (ФИО, группа, дата, преподаватель)
берутся из YAML-заголовка каждого отчёта.

Сборка всех отчётов:

```bash
bash generate_reports.sh
```

Сборка одного отчёта:

```bash
bash generate_reports.sh reports/practice1.md
```

Результат появится рядом с исходником: `reports/practice1.pdf`. Скрипт использует
XeLaTeX, если он доступен, иначе автоматически переключается на tectonic. Движок
можно задать явно: `PDF_ENGINE=tectonic bash generate_reports.sh`.

Если нужно переопределить дату:

```bash
REPORT_DATE='«15» ноября 2026 г.' bash generate_reports.sh
```

## Git и GitHub

Инициализация репозитория и первый коммит:

```bash
git init
git add .
git commit -m "Практика 1: ошибки, исключения и первые тесты"
```

Добавление удалённого репозитория и отправка:

```bash
git remote add origin https://github.com/Andreu2212/Java.git
git branch -M main
git push -u origin main
```

Если в GitHub уже создан репозиторий с веткой `master`, используйте:

```bash
git branch -M master
git push -u origin master
```

Проверка состояния:

```bash
git status
git remote -v
```

## Правила .gitignore

- исключается `target/`, `.idea/`, `*.iml`, `.vscode/`, `*.class`;
- все `*.pdf` игнорируются, **кроме** готовых отчётов в `reports/`;
- исключается системный мусор (`.DS_Store`, `Thumbs.db`, `desktop.ini` и т. п.).

## Статус

- [x] Практика 1 — ошибки, исключения и первые тесты
- [x] Практика 2 — интерфейсы и полиморфизм
- [x] Практика 3 — интерфейсы и полиморфизм: расширения
- [x] Практика 4 — исключения и тестирование: дополнительные сценарии
- [x] Практика 5 — generics и коллекции
- [x] Практика 6 — стандартная библиотека Java
- [x] Практика 7 — файлы и потоки ввода-вывода
- [x] Практика 8 — Stream API
- [x] Практика 9 — многопоточность
- [x] Практика 10 — Callable, Future и CompletableFuture

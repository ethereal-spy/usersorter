# UserSorter

Java-приложение для загрузки и сортировки коллекции
пользователей (`User`). Сортировка выполняется тремя ручными алгоритмами
через паттерн «Стратегия», поддерживается режим «чёт/нечёт» по `id`,
дозапись результатов в файл и многопоточный подсчёт вхождений. Реализован веб-интерфейс. 

## Технологии

- Java 17
- Maven
- JUnit 5 (тесты)
- NIO (`java.nio.file`) для чтения/записи файлов
- Многопоточность (`ExecutorService`)

## Состав команды

| № | Участник | Зона ответственности |
|---|----------|----------------------|
| 1 | Кашникова Полина | `User`, Builder, валидация, компараторы, `Main`, `README`, мержи |
| 2 | Добрынин Степан| Паттерн «Стратегия», `BubbleSort`, `InsertionSort`, `SelectionSort`, `SortContext` |
| 3 | Срибный Фёдор| `ConsoleMenu`, источники данных (ручной/рандом/файл), стримы (доп. 3) |
| 4 | Шапаренко Тарас| Кастомная коллекция `CustomList` (доп. 3*) |
| 5 | Мысливцева Анастасия| Режим чёт/нечёт (`EvenOddSort`, доп. 1) и запись результатов в файл (`FileAppender`, доп. 2) |
| 6 | Володин Александр| Многопоточный подсчёт вхождений (доп. 4), веб-интерфейс|

Выполнены основное и все дополнительные задания.

## Архитектура

src/main/java/ru/project/usersorter/
├── collection/ CustomList
├── comparator/ UserComparators
├── counter/ OccurrenceCounter
├── io/ FileAppender, FileUserDataSource, ManualUserDataSource, RandomUserDataSource, UserDataSource, UserStreams
├── model/ User, UserField
├── sort/ SortStrategy, SortContext, BubbleSort, InsertionSort, SelectionSort
│ └── evenodd/ EvenOddSort
├── ui/ ConsoleMenu, MenuActions
├── validation/ Validator
├── web/
├── Main.java
└── WebMain.java

## Формат файла

Входной файл — UTF-8, по одной записи на строку:
id;name;email

Пустые строки и строки, начинающиеся с `#`, пропускаются (включая заголовки
блоков, которые пишет `FileAppender`). BOM в начале файла допускается.

При дозаписи результата `FileAppender` добавляет блок:
algorithm=BubbleSort;field=id;mode=ASC;size=2

## Сборка и запуск

```bash
# тесты 
mvn -B test

# запуск
java -cp target/classes ru.project.usersorter.Main

Тесты
JUnit 5 (src/test/java)
Файловые тесты — через @TempDir, без записи в реальные пути проекта.

# Архитектура проекта Unolingo

Документ описывает, как проект приведён к принципам ООП и SOLID и какие паттерны GoF
используются. Приложение — учебный тренажёр английского на JavaFX + Spring Boot + JPA.

## 1. Слои приложения

| Слой | Пакеты | Ответственность |
|------|--------|-----------------|
| Представление | `view.dashboard`, `view.navigation`, `*.fxml`, `css` | Создание JavaFX-элементов, навигация между экранами, диалоги |
| Контроллеры | `controller`, `controller.AuthControllers` | Обработка действий пользователя, связывание view и прикладных сервисов |
| Прикладные сервисы | `service.learning`, `service.learningservices`, `service.progress`, `service.mail`, `service.AuthService` | Сценарии использования: запуск урока, проверка ответа, завершение, прогресс, аутентификация |
| Домен | `domain`, методы сущностей | Бизнес-правила и инварианты, не зависящие от UI и БД |
| Инфраструктура | `repository`, `service.security` | Доступ к данным, хеширование паролей, отправка почты |

Зависимости направлены внутрь: контроллеры и представление зависят от сервисов,
сервисы — от домена и репозиториев, домен не зависит ни от чего, кроме JDK.

## 2. Принципы SOLID

| Принцип | Где реализован |
|---------|----------------|
| **SRP** | `DashboardController` разделён на роутер, `LessonSession` (состояние), `LearningFlowService` (сценарии), `DashboardDialogs` (диалоги). `LessonProgressService` разделён на `LessonAttemptService`, `DailyStatsService`, `UserLevelService`. |
| **OCP** | Новый тип упражнения добавляется новой реализацией `AnswerChecker` и регистрацией в `AnswerCheckerFactory`, без изменения `ExerciseService`. |
| **LSP** | `TranslationAnswerChecker`, `MultipleChoiceAnswerChecker`, `WordOrderAnswerChecker` взаимозаменяемы через контракт `AnswerChecker`. `BCryptPasswordHasher` заменяем любой реализацией `PasswordHasher`. |
| **ISP** | Узкие интерфейсы: `AnswerChecker`, `PasswordHasher`, `MailSender`, `ViewNavigator`. |
| **DIP** | Сервисы зависят от абстракций: `PasswordResetService` → `MailSender`, `AuthService` → `PasswordHasher`, `ExerciseService` → `AnswerCheckerFactory`, контроллеры → `ViewNavigator`. |

## 3. Паттерны GoF

| Паттерн | Роль в проекте | Файлы |
|---------|----------------|-------|
| **Strategy** | Разные алгоритмы проверки ответа для каждого типа упражнения | `service/learningservices/checking/AnswerChecker.java` и реализации |
| **Factory** | Выбор стратегии по `ExerciseType` | `service/learningservices/checking/AnswerCheckerFactory.java` |
| **Facade** | Единая точка загрузки FXML и настройки `Stage`; координация завершения урока | `view/navigation/FxmlViewNavigator.java`, `service/progress/LessonProgressService.java` |
| **Repository** | Абстракция доступа к данным поверх Spring Data JPA | `repository/**` |
| **DTO** | Перенос данных между слоями без раскрытия сущностей | `dto/**` |
| **Dependency Injection** | Внедрение зависимостей через конструктор (`@RequiredArgsConstructor`) | Все `@Service`, `@Controller`, `@Component` |

Дополнительно используются:
- **Value Object / Enum** — `EnglishLevel`, `ExerciseType`, `ProgressStatus`;
- **Policy** — `ExamPolicy`, `PasswordPolicy` (инкапсуляция бизнес-правил);
- **Rich Domain Model** — `User.upgradeLevelIfPassed(...)`, `Lesson.isFinalExam()`, `CourseUnit.isFinalExam()`.

## 4. Разделение DashboardController

До рефакторинга контроллер совмещал шесть ответственностей: навигацию, состояние
прохождения, бизнес-логику, диалоги, форматирование результата экзамена и даже
захардкоженный список ID финальных экзаменов.

После разделения:

| Компонент | Ответственность |
|-----------|-----------------|
| `DashboardController` | Роутер: переключает экраны и связывает view с сервисами |
| `LessonSession` | Текущее состояние: курс, урок, упражнения, индекс вопроса, попытка, режим практики |
| `LearningFlowService` | Прикладные сценарии: следующий урок, запуск, проверка ответа, завершение |
| `LessonLaunchResult` | Результат запуска урока: `STARTED`, `LOCKED`, `NO_EXERCISES` |
| `LessonOutcome` | Результат завершения: урок/экзамен, процент, факт сдачи |
| `DashboardDialogs` | Диалоговые окна: заблокированный урок, завершённый курс, результат экзамена |

Хардкод `FINAL_EXAM_IDS` удалён: признак экзамена определяется доменным методом
`Lesson.isFinalExam()`, который опирается на `CourseUnit.isFinalExam()`.

## 5. Доменные правила

| Класс | Правило |
|-------|---------|
| `EnglishLevel` | Допустимые уровни CEFR, `from(String)`, `next()`, `names()`; замена регулярки и магических строк |
| `ExerciseType` | Типы упражнений и русские подписи, `from(String)` |
| `ProgressStatus` | `NOT_STARTED`, `IN_PROGRESS`, `COMPLETED`; хранится как строка (`@Enumerated(EnumType.STRING)`) |
| `ExamPolicy` | Проходной балл 70%, `isPassed(correct, total)` |
| `PasswordPolicy` | Минимальная длина пароля |
| `User` | `upgradeLevelIfPassed(EnglishLevel)` — повышение уровня только после экзамена своего уровня |

## 6. Безопасность и почта

- `PasswordHasher` — абстракция хеширования, `BCryptPasswordHasher` — реализация на BCrypt.
- `PasswordPolicy` — единая проверка требований к паролю.
- `MailSender` — абстракция отправки писем, `EmailService` — единственная реализация.
- `PasswordResetService` зависит от `MailSender`, а не от конкретного `EmailService`.

## 7. Навигация

- `FxmlViews` — все пути к FXML в одном месте.
- `ViewNavigator` — контракт открытия экрана.
- `FxmlViewNavigator` — загрузка FXML, `setControllerFactory`, настройка `Stage`.

Дублирование метода `openWindow` в четырёх контроллерах устранено.

## 8. Тесты

Чистая логика покрыта unit-тестами (JUnit 5):

| Тест | Что проверяет |
|------|---------------|
| `EnglishLevelTest` | парсинг уровней, переход к следующему, границы C2 |
| `ExamPolicyTest` | проходной балл, пустой экзамен |
| `PasswordPolicyTest` | минимальная длина пароля |
| `AnswerCheckerTest` | стратегии проверки ответов |
| `UserTest` | повышение уровня после экзамена |
| `LessonSessionTest` | состояние прохождения урока |

Запуск:

```bash
mvn test
```

## 9. Запуск приложения

```bash
mvn javafx:run
```

или запуск `com.valek.Main` из IDE. Требуется PostgreSQL с настройками из
`src/main/resources/application.properties`.

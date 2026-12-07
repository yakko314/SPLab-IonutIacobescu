# 100% / Platinum Trophy Game Guide

A Spring Boot 3 (Java 17, Gradle, Spring Web, Spring Data JPA, H2) RESTful API and minimal single-page web UI for managing 100% / Platinum Trophy completion guides structured as a 3-level tree using explicit **Gang of Four (GoF)** design patterns.

---

## Architecture & GoF Design Patterns

### 1. Composite Pattern (`GuideComponent`)
The guide hierarchy is modeled as a uniform 3-level tree implementing a shared `GuideComponent` interface (`getTitle()`, `getEstimatedMinutes()`, `getMissableCount()`, `accept(GuideVisitor)`):

- **Root Composite — `GameGuide`**: Represents a full game guide (`id`, `title`, `platform`, `List<GuideChapter> chapters`). Delegates `getEstimatedMinutes()` and `getMissableCount()` by aggregating its chapters, and propagates `accept(visitor)` down the tree.
- **Branch Composite — `GuideChapter`**: Represents an ordered chapter/course (`id`, `title`, `orderIndex`, `List<AchievementTask> tasks`). Aggregates metrics across its child tasks and propagates `accept(visitor)`.
- **Leaf — `AchievementTask`**: Represents an individual step or block (`id`, `title`, `blockType` in `{HINT, MAP_IMAGE, TIME_ESTIMATE, MISSABLE_WARNING}`, `content`, `estimatedMinutes`, `missable`, `completed`). Returns its own duration and missable count (`1` if `missable`, else `0`).

### 2. Visitor Pattern (`GuideVisitor` & `SummaryVisitor`)
Operations over the Composite tree are decoupled from entity classes via `GuideVisitor`:

- **`GuideVisitor`**: Declares `visitGuide(GameGuide)`, `visitChapter(GuideChapter)`, and `visitTask(AchievementTask)`.
- **`SummaryVisitor`**: Traverses the tree via `guide.accept(summaryVisitor)` to accumulate `totalChapters`, `totalTasks`, `completedTasks`, raw `totalEstimatedMinutes`, `missableCount`, `missableWarnings` (`List<String>`), and `mapImages` (`List<String>`) into `GuideSummaryDTO`.

### 3. Strategy Pattern (`TimeEstimateStrategy`)
Time estimate adjustments are encapsulated behind `TimeEstimateStrategy` (`int adjustMinutes(int rawMinutes)`) with Spring-managed `@Component` beans selected at runtime via the `mode` query parameter:

- **`StandardEstimateStrategy` (`"standard"`)**: Returns `rawMinutes` unchanged for speedrun/optimal routing.
- **`CasualEstimateStrategy` (`"casual"`)**: Applies a 25% exploration buffer (`(int) Math.ceil(rawMinutes * 1.25)`).

---

## REST API Endpoints

- **Add Nodes (`<add>`)**
  - `POST /api/guides` — Create a `GameGuide`
  - `POST /api/guides/{guideId}/chapters` — Add a `GuideChapter` to a guide
  - `POST /api/chapters/{chapterId}/tasks` — Add an `AchievementTask` to a chapter
- **View Tree (`<view>`)**
  - `GET /api/guides` — List all guides
  - `GET /api/guides/{guideId}` — Retrieve the full nested 3-level JSON tree
- **Summary (`<summary>`)**
  - `GET /api/guides/{guideId}/summary?mode=standard|casual` — Run `SummaryVisitor` and apply the chosen `TimeEstimateStrategy`

---

## Running Locally

```bash
# Run tests
./gradlew test

# Start the application
./gradlew bootRun
```

- **Web UI**: http://localhost:8080/
- **H2 Console**: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:mem:gameguidedb`, username: `sa`, blank password)

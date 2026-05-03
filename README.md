# Laboratory Work №2 — CSV, XML & JSON

Maven project (Java **17+**) for the individual task: CSV/XML/JSON parsing, refactoring patterns, **TestNG** tests, and **JaCoCo** coverage (minimum **70%** line coverage on `mvn verify`).

## Requirements

- [JDK 17](https://openjdk.org/) or newer on `PATH` (`java` / `javac` from the JDK, not only a JRE)
- [Apache Maven](https://maven.apache.org/) 3.9+ (or use the Maven bundled with your IDE)

## Build and coverage

```bash
mvn clean verify
```

- Tests: TestNG suite `src/test/resources/testng.xml`
- HTML coverage report: `target/site/jacoco/index.html` (open in a browser for the assignment screenshot)

## Run demo

```bash
mvn -q exec:java -Dexec.mainClass="lab2.Lab2Application"
```

Or run the `main` method of `lab2.Lab2Application` from the IDE.

## Layout

| Path | Purpose |
|------|---------|
| `src/main/java/csv_parsing/` | OpenCSV & Commons CSV writers; four parsing approaches |
| `src/main/java/xml_parsing/` | DOM, SAX, XPath parsers |
| `src/main/java/json_parsing/` | `org.json.simple` I/O and XML→JSON |
| `src/main/java/refactoring/` | Refactored I/O / `java.time` examples |
| `src/main/resources/data/` | Sample `students.csv`, `students.xml`, `students.json` |
| `docs/XML_PARSERS_COMPARISON.md` | Written parser comparison (deliverable) |
| `docs/REFACTORING_NOTES.md` | Refactoring explanations (deliverable) |

## Remote

Upstream repository: [https://github.com/andrblvck/GIT.ind](https://github.com/andrblvck/GIT.ind)

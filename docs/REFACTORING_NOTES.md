# Refactoring notes (Part IV)

Changes documented in code and summarized here for submission.

## try-with-resources

Legacy pattern: open streams in `try`, close in `finally` with null checks. **Refactored:** single `try (Resource r = ...) { }` so close is automatic and exceptions are handled consistently.

## `Path` and `Files` instead of `File`

Legacy pattern: `new File(String path)` and `new FileInputStream(file)`. **Refactored:** `Path path = Path.of(...)` and `Files.newInputStream(path)`, `Files.newBufferedReader(path, UTF_8)`, etc., per assignment requirements.

## `StandardCharsets.UTF_8`

Legacy pattern: `new InputStreamReader(stream)` or `getBytes()` without charset. **Refactored:** always pass `StandardCharsets.UTF_8` for readers/writers and explicit charset APIs to avoid platform default encoding bugs.

## Date and time (`java.time`)

Legacy pattern: `new Date()`, `Calendar.getInstance()`, or string concatenation timestamps. **Refactored:** `Instant.now()` with `DateTimeFormatter.ISO_INSTANT` (see `refactoring.RefactoredIoExample.appendLogLine`).

## Empty catch blocks

Not used anywhere: errors are propagated as `IOException` or handled with meaningful behavior, matching the requirement not to leave empty catches.

## Deprecated APIs

Where older snippets might use deprecated constructors or APIs, the refactored module prefers NIO.2, `java.time`, and explicit charsets. See class-level Javadoc on `refactoring.RefactoredIoExample` and `refactoring.LegacyPatternsReference`.

package refactoring;

/**
 * Reference listing of <strong>legacy patterns</strong> that must not be used in new code.
 * The refactored equivalents live in {@link RefactoredIoExample}.
 * <p>
 * Patterns addressed (conceptual — this class contains no executable deprecated calls):
 * <ul>
 *   <li>{@code File} + {@code FileInputStream} without try-with-resources → {@code Path} + {@code Files} + try-with-resources.</li>
 *   <li>{@code Reader}/{@code Writer} without charset → always pass {@code StandardCharsets.UTF_8}.</li>
 *   <li>{@code java.util.Date} / {@code Calendar} for timestamps → {@code java.time.Instant} and formatters.</li>
 *   <li>Empty {@code catch} blocks → log or rethrow with context; never swallow.</li>
 * </ul>
 */
public final class LegacyPatternsReference {

    private LegacyPatternsReference() {
    }
}

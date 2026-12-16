package org.ejavdge.file;

import org.ejavdge.domain.Fixture;
import org.ejavdge.effect.Effect;
import org.ejavdge.error.InvariantViolation;
import org.ejavdge.scalar.text.Text;

/**
 * Checks a program against a single example.
 * <p>
 * The fixture input is passed to the program verbatim. Expected and actual
 * output are trimmed before comparison. On a mismatch, the exception
 * includes the input and both compared outputs.
 */
public final class AssertionProgram implements Effect {
    /**
     * The input and expected output of the example.
     */
    private final Fixture fixture;

    /**
     * The program to run against the example.
     */
    private final Program program;

    /**
     * Creates a deferred check of the program against the fixture.
     *
     * @param f the fixture to check
     * @param p the program under test
     */
    public AssertionProgram(final Fixture f, final Program p) {
        this.fixture = f;
        this.program = p;
    }

    /**
     * Runs the program once with the fixture input and compares its output
     * with the expected output.
     *
     * @throws InvariantViolation if the output differs, the fixture cannot be
     *         read, or the program fails to run
     */
    @Override
    public void perform() throws InvariantViolation {
        final var input = this.fixture.input();
        final var expected = this.fixture.expected().trim();
        final var actual = this.program.outcomeOf(new Text.Of(input)).trim();
        if (!expected.equals(actual)) {
            throw new InvariantViolation(
                """
                given:
                %s

                expected:
                %s

                actual:
                %s

                """.formatted(input, expected, actual)
            );
        }
    }
}

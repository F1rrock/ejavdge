package org.ejavdge.file;

import org.ejavdge.domain.Fixture;
import org.ejavdge.effect.Effect;
import org.ejavdge.effect.Sequence;
import org.ejavdge.error.InvariantViolation;
import org.ejavdge.items.Items;
import org.ejavdge.items.Map;

/**
 * Checks a program against a collection of examples in fixture order.
 * <p>
 * Each example is checked by {@link AssertionProgram}. A failed check
 * stops the sequence and propagates its exception to the caller.
 */
public final class AssertionsOfProgram implements Effect {
    /**
     * The sequence of example checks.
     */
    private final Effect origin;

    /**
     * Creates a deferred sequence of program checks.
     *
     * @param p the program under test
     * @param fs the fixtures to use in order
     */
    public AssertionsOfProgram(final Program p, final Items<Fixture> fs) {
        this.origin = new Sequence(
            new Map<>(
                fixture -> new AssertionProgram(fixture, p),
                fs
            )
        );
    }

    /**
     * Runs the example checks. An empty collection completes immediately.
     *
     * @throws InvariantViolation if the fixtures cannot be read or an example
     *         check fails
     */
    @Override
    public void perform() throws InvariantViolation {
        this.origin.perform();
    }
}

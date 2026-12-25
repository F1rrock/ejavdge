package org.ejavdge.file;

import org.ejavdge.error.InvariantViolation;
import org.ejavdge.scalar.text.Text;

/**
 * A {@link Program} decorator that converts CRLF ({@code \r\n}) to LF
 * ({@code \n}) in the program's output.
 */
public final class WithLfOutput implements Program {
    /**
     * The wrapped program that produces the output.
     */
    private final Program origin;

    /**
     * Creates a decorator over the given program.
     *
     * @param p the program whose output is normalized
     */
    public WithLfOutput(final Program p) {
        this.origin = p;
    }

    /**
     * Runs the wrapped program and normalizes the line endings in its output.
     *
     * @param i the input passed directly to the wrapped program
     * @return the program output with each CRLF sequence replaced by LF
     * @throws InvariantViolation if the wrapped program fails to run
     */
    @Override
    public String outcomeOf(final Text i) throws InvariantViolation {
        return this.origin.outcomeOf(i).replace("\r\n", "\n");
    }
}

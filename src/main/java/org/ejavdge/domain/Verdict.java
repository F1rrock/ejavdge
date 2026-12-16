package org.ejavdge.domain;

import org.ejavdge.error.InvariantViolation;

/**
 * A contract for a verdict, representing the outcome of an operation that can
 * either succeed or fail.
 * <p>
 * {@link org.ejavdge.domain.report.AwaitingOf} uses a verdict to wait
 * for a condition such as the readiness of a run report.
 */
@FunctionalInterface
public interface Verdict {

    /**
     * Returns whether the operation associated with this verdict succeeded.
     *
     * @return {@code true} if the operation succeeded, {@code false} otherwise
     * @throws InvariantViolation if an invariant is violated while evaluating
     *         the verdict
     */
    boolean ok() throws InvariantViolation;
}

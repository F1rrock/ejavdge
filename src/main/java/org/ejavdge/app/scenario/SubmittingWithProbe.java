package org.ejavdge.app.scenario;

import org.ejavdge.effect.Effect;
import org.ejavdge.effect.Sequence;
import org.ejavdge.error.InvariantViolation;

/**
 * Probes a solution locally before submitting it and waiting for the report.
 * <p>
 * A failed probe stops the sequence and propagates the probe diagnostic.
 */
public final class SubmittingWithProbe implements Effect {
    private final Effect origin;

    /**
     * Creates a sequence that runs the local probe before submission.
     *
     * @param p the local probe to perform
     * @param s the submission to run after a successful probe
     */
    public SubmittingWithProbe(final ProbingOfSolution p, final SubmittingWithConfirmation s) {
        this(new Sequence(p, s));
    }

    /**
     * Creates a submission scenario that delegates to the given
     * effect.
     *
     * @param e the effect to delegate to
     */
    public SubmittingWithProbe(final Effect e) {
        this.origin = e;
    }

    /**
     * Runs the probe, submits the solution, and waits for the report.
     * @throws InvariantViolation if the probe, submission, or report wait fails
     */
    @Override
    public void perform() throws InvariantViolation {
        this.origin.perform();
    }
}

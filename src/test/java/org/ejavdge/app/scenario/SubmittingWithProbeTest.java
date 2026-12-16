package org.ejavdge.app.scenario;

import junit.framework.TestCase;
import org.ejavdge.error.InvariantViolation;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.assertThrows;

public final class SubmittingWithProbeTest extends TestCase {
    public void testSubmitCallsWithPassedProbe() {
        final var calls = new AtomicInteger(0);
        new SubmittingWithProbe(
            new ProbingOfSolution(() -> {}),
            new SubmittingWithConfirmation(calls::incrementAndGet)
        ).perform();
        assertEquals(1, calls.get());
    }

    public void testStopBeforeSubmittingWhenProbeFails() {
        final var calls = new AtomicInteger(0);
        final var failure = new InvariantViolation("Example output does not match.");
        final var submission = new SubmittingWithProbe(
            new ProbingOfSolution(() -> {
                throw failure;
            }),
            new SubmittingWithConfirmation(calls::incrementAndGet)
        );
        assertSame(failure, assertThrows(InvariantViolation.class, submission::perform));
        assertEquals(0, calls.get());
    }

    public void testBrokenSubmit() {
        try {
            new SubmittingWithProbe(
                new ProbingOfSolution(() -> {}),
                new SubmittingWithConfirmation(() -> {
                    throw new InvariantViolation("Can not submit.");
                })
            ).perform();
        } catch (final InvariantViolation e) {
            return;
        }
        fail("InvariantViolation");
    }
}

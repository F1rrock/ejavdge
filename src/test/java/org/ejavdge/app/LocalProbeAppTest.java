package org.ejavdge.app;

import junit.framework.TestCase;
import org.ejavdge.app.scenario.ProbingOfSolution;
import org.ejavdge.error.InvariantViolation;
import org.ejavdge.scalar.text.Text;
import org.ejavdge.workspace.out.WithReport;

import java.util.concurrent.atomic.AtomicInteger;

public final class LocalProbeAppTest extends TestCase {
    public void testPrintSuccessAfterProbe() {
        final var output = new StringBuilder();
        new LocalProbeApp(
            new ProbingOfSolution(() -> {}),
            text -> output.append(text.content())
        ).run();
        assertEquals(
            "\u001B[32mSuccess: all local tests passed!\u001B[0m",
            output.toString()
        );
    }

    public void testPrintProbeFailure() {
        final var output = new StringBuilder();
        new LocalProbeApp(
            new ProbingOfSolution(() -> {
                throw new InvariantViolation("Example output does not match.");
            }),
            new WithReport(text -> output.append(text.content()))
        ).run();
        assertEquals(
            "\u001B[31mError: Example output does not match.\u001B[0m",
            output.toString()
        );
    }

    public void testRunProbeOnce() {
        final var calls = new AtomicInteger(0);
        new LocalProbeApp(
            new ProbingOfSolution(calls::incrementAndGet),
            Text::content
        ).run();
        assertEquals(1, calls.get());
    }

    public void testOutputNotCalledBeforeRun() {
        final var calls = new AtomicInteger(0);
        new LocalProbeApp(
            new ProbingOfSolution(() -> {}),
            text -> calls.incrementAndGet()
        );
        assertEquals(0, calls.get());
    }

    public void testFromEffect() {
        final var calls = new AtomicInteger(0);
        new LocalProbeApp(
            calls::incrementAndGet
        ).run();
        assertEquals(1, calls.get());
    }

    public void testFromBrokenEffect() {
        try {
            new LocalProbeApp(
                () -> {
                    throw new InvariantViolation("There is no effect.");
                }
            ).run();
        } catch (final InvariantViolation e) {
            return;
        }
        fail("InvariantViolation");
    }
}

package org.ejavdge.app;

import junit.framework.TestCase;
import org.ejavdge.app.scenario.ProbingOfSolution;
import org.ejavdge.app.scenario.SubmittingWithConfirmation;
import org.ejavdge.app.scenario.SubmittingWithProbe;
import org.ejavdge.domain.Fixture;
import org.ejavdge.domain.report.LastReport;
import org.ejavdge.error.InvariantViolation;
import org.ejavdge.file.AssertionsOfProgram;
import org.ejavdge.items.Items;
import org.ejavdge.scalar.text.Text;
import org.ejavdge.workspace.out.WithReport;

import java.util.concurrent.atomic.AtomicBoolean;

public final class ProbedSubmitAppTest extends TestCase {
    public void testRunsEffectsInOrder() throws InvariantViolation {
        final var calls = new StringBuilder();
        new ProbedSubmitApp(
            new SubmittingWithProbe(
                new ProbingOfSolution(() -> calls.append("Probe")),
                new SubmittingWithConfirmation(() -> calls.append("Submit"))
            ),
            new LastReport(
                new Text.Of("Report")
            ),
            text -> calls.append(text.content())
        ).run();
        assertEquals("ProbeSubmitReport", calls.toString());
    }

    public void testReportMismatchBeforeSubmission() {
        final var output = new StringBuilder();
        new ProbedSubmitApp(
            new SubmittingWithProbe(
                new ProbingOfSolution(
                    new AssertionsOfProgram(
                        Text::content,
                        new Items.Of<>(
                            new Fixture.Of(new Text.Of("2"), new Text.Of("3"))
                        )
                    )
                ),
                new SubmittingWithConfirmation(() -> {
                    throw new AssertionError("Unexpected submission");
                })
            ),
            new LastReport(() -> {
                throw new AssertionError("Unexpected server report");
            }),
            new WithReport(text -> output.append(text.content()))
        ).run();
        assertEquals(
            "\u001B[31m" + """
            Error: given:
            2

            expected:
            3

            actual:
            2""" + "\u001B[0m",
            output.toString()
        );
    }

    public void testPropagatesSubmitFailure() {
        final var report = new AtomicBoolean(false);
        try {
            new ProbedSubmitApp(
                new SubmittingWithProbe(
                    () -> {
                        throw new InvariantViolation("Submission failed");
                    }
                ),
                new LastReport(
                    () -> {
                        report.set(true);
                        return "report";
                    }
                ),
                Text::content
            ).run();
            fail("InvariantViolation");
        } catch (final InvariantViolation e) {
            assertFalse(report.get());
        }
    }

    public void testPropagatesReportFailure() {
        final var submit = new AtomicBoolean(false);
        try {
            new ProbedSubmitApp(
                new SubmittingWithProbe(
                    () -> submit.set(true)
                ),
                new LastReport(
                    () -> {
                        throw new InvariantViolation("Report failed");
                    }
                ),
                Text::content
            ).run();
            fail("InvariantViolation");
        } catch (final InvariantViolation err) {
            assertTrue(submit.get());
        }
    }
}

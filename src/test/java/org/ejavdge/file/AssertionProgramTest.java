package org.ejavdge.file;

import junit.framework.TestCase;
import org.ejavdge.domain.Fixture;
import org.ejavdge.error.InvariantViolation;
import org.ejavdge.scalar.text.Text;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.assertThrows;

public final class AssertionProgramTest extends TestCase {
    public void testPassFixtureInputAndCompareTrimmedOutput() {
        final var calls = new AtomicInteger(0);
        final var given = " 23\n";
        final var assertion = new AssertionProgram(
            new Fixture.Of(new Text.Of(given), new Text.Of("  answer")),
            input -> {
                calls.incrementAndGet();
                assertEquals(given, input.content());
                return "answer\n";
            }
        );
        assertEquals(0, calls.get());
        assertion.perform();
        assertEquals(1, calls.get());
    }

    public void testPropagateProgramFailure() {
        final var failure = new InvariantViolation("Program could not run.");
        final var assertion = new AssertionProgram(
            new Fixture.Of(new Text.Of("input"), new Text.Of("expected")),
            input -> {
                throw failure;
            }
        );
        assertSame(failure, assertThrows(InvariantViolation.class, assertion::perform));
    }
}

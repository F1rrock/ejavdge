package org.ejavdge.file;

import junit.framework.TestCase;
import org.ejavdge.domain.Fixture;
import org.ejavdge.error.InvariantViolation;
import org.ejavdge.items.Items;
import org.ejavdge.scalar.text.Text;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertThrows;

public final class AssertionsOfProgramTest extends TestCase {
    public void testCheckSamplesInOrder() {
        final var inputs = new ArrayList<String>();
        new AssertionsOfProgram(
            input -> {
                final var value = input.content();
                inputs.add(value);
                return value + "\n";
            },
            new Items.Of<>(
                new Fixture.Of(new Text.Of("1"), new Text.Of(" 1 ")),
                new Fixture.Of(new Text.Of("2"), new Text.Of("2"))
            )
        ).perform();
        assertEquals(List.of("1", "2"), inputs);
    }

    public void testSkipExecutionForEmptyFixtures() {
        new AssertionsOfProgram(
            input -> {
                fail("Unexpected program execution");
                return "nothing";
            },
            new Items.Of<>()
        ).perform();
    }

    public void testStopAfterFirstMismatch() {
        final var inputs = new ArrayList<String>();
        final var assertions = new AssertionsOfProgram(
            input -> {
                final var value = input.content();
                inputs.add(value);
                return value;
            },
            new Items.Of<>(
                new Fixture.Of(new Text.Of("1"), new Text.Of("2")),
                new Fixture.Of(new Text.Of("3"), new Text.Of("3"))
            )
        );
        final var error = assertThrows(InvariantViolation.class, assertions::perform);
        assertEquals(List.of("1"), inputs);
        assertEquals(
            """
            given:
            1

            expected:
            2

            actual:
            1

            """,
            error.getMessage()
        );
    }
}

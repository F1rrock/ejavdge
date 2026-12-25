package org.ejavdge.file;

import junit.framework.TestCase;
import org.ejavdge.scalar.text.Text;

public final class WithLfOutputTest extends TestCase {
    public void testReplaceCrLfInOutput() {
        final var input = new Text.Of("sample\r\n");
        final var program = new WithLfOutput(
            given -> {
                assertSame(input, given);
                return "first\r\nsecond\nthird\r\n";
            }
        );
        assertEquals("first\nsecond\nthird\n", program.outcomeOf(input));
    }
}

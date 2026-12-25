package org.ejavdge.app.scenario;

import org.ejavdge.contest.ContestResource;
import org.ejavdge.contest.MainPage;
import org.ejavdge.contest.ProblemPage;
import org.ejavdge.dom.engine.XmlEngine;
import org.ejavdge.domain.problem.*;
import org.ejavdge.domain.solution.SourceFromTemplate;
import org.ejavdge.domain.solution.TemplateOfSolution;
import org.ejavdge.domain.solution.ProbNameOf;
import org.ejavdge.effect.Effect;
import org.ejavdge.error.InvariantViolation;
import org.ejavdge.file.*;
import org.ejavdge.scalar.bytes.Memo;
import org.ejavdge.scalar.text.Text;
import org.ejavdge.web.context.ProbId;

/**
 * Runs a Java solution locally against the examples of its contest problem.
 * <p>
 * The probe looks up the problem identified by the solution file and runs
 * its examples with the problem's optional Java header and footer.
 * {@link WithLfOutput} converts CRLF line endings in the program's
 * output to LF before comparison. The first output mismatch stops
 * the probe with an {@link InvariantViolation} containing the given
 * input, expected output, and actual output.
 */
public final class ProbingOfSolution implements Effect {

    /**
     * The effect that performs the probe.
     */
    private final Effect origin;

    /**
     * Creates a deferred probe for the given Java program and contest.
     * The problem lookup, source preparation, and execution take place when
     * {@link #perform()} is called.
     *
     * @param p the Java program to probe against the examples
     * @param e the XML engine used to evaluate XPath selections on contest
     *          pages
     * @param r the contest resource providing access to the contest system
     */
    public ProbingOfSolution(final JavaProgram p, final XmlEngine e, final ContestResource r) {
        this(new ProbingOfSolution.AgainstProblemSamples(p, e, r));
    }

    /**
     * Creates a probe that delegates to the given effect.
     *
     * @param e the effect to perform
     */
    public ProbingOfSolution(final Effect e) {
        this.origin = e;
    }

    /**
     * Executes the underlying probe.
     *
     * @throws InvariantViolation if the probe fails
     */
    @Override
    public void perform() throws InvariantViolation {
        this.origin.perform();
    }

    /**
     * A probe that uses the examples from the solution's problem page.
     * <p>
     * The problem name from {@link ProbNameOf} is resolved with
     * {@link ProbByName}. Each probe uses the same problem ID to fetch the
     * examples and to assemble the source with {@link TemplateOfSolution}.
     * The resulting source is shared by all runs in that probe.
     */
    public static final class AgainstProblemSamples implements Effect {
        /**
         * The original program to probe.
         */
        private final JavaProgram program;
        /**
         * The XML engine used to read the contest pages.
         */
        private final XmlEngine engine;
        /**
         * The authenticated contest resource.
         */
        private final ContestResource resource;

        /**
         * Creates a probe for the given program and contest.
         *
         * @param p the original Java program
         * @param e the XML engine used to read the main page and problem statement
         * @param r the authenticated contest resource
         */
        public AgainstProblemSamples(final JavaProgram p, final XmlEngine e, final ContestResource r) {
            this.program = p;
            this.engine = e;
            this.resource = r;
        }

        /**
         * Resolves the problem and checks its examples in order using
         * {@link AssertionsOfProgram}.
         *
         * @throws InvariantViolation if the problem cannot be resolved, the
         *         examples or source cannot be prepared, the program fails to
         *         run, or its output differs from the expected output
         */
        @Override
        public void perform() throws InvariantViolation {
            final var name = new ProbNameOf(this.program).content();
            final var id = new ProbByName(
                this.engine,
                new MainPage(this.resource),
                new Text.Of(name)
            ).value();
            new AssertionsOfProgram(
                new WithLfOutput(
                    new JavaProgram.WithSource(
                        this.program,
                        new Memo(
                            new SourceFromTemplate(
                                new TemplateOfSolution(id, name, this.resource),
                                new ContentOf(this.program)
                            )
                        )
                    )
                ),
                new ProbExamples(
                    new ProbBrief(
                        this.engine,
                        new ProblemPage(
                            this.resource,
                            new ProbId(id)
                        )
                    )
                )
            ).perform();
        }
    }
}

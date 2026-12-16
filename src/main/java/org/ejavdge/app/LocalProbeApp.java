package org.ejavdge.app;

import org.ejavdge.app.scenario.ProbingOfSolution;
import org.ejavdge.app.setup.*;
import org.ejavdge.auth.Session;
import org.ejavdge.contest.ContestResource;
import org.ejavdge.effect.Effect;
import org.ejavdge.file.JavaProgram;
import org.ejavdge.scalar.text.Notice;
import org.ejavdge.scalar.text.Text;
import org.ejavdge.scalar.text.palette.Green;
import org.ejavdge.web.context.Credentials;
import org.ejavdge.web.context.Location;
import org.ejavdge.workspace.out.Out;
import org.ejavdge.workspace.out.WritingOf;

/**
 * Runs a Java solution locally against the samples of its contest problem.
 * <p>
 * The {@link ProbingOfSolution} scenario stops at the first mismatch and
 * provides the input and outputs in its exception. A successful probe prints
 * {@code "Success: all local tests passed!"} in green. The default output
 * channel renders probe failures as error messages.
 */
public final class LocalProbeApp implements App {
    private final Effect src;

    /**
     * Creates an application that probes the given solution against the
     * samples of the problem identified by the solution file's marker,
     * using the default connection settings from {@code .env} and
     * standard output.
     *
     * @param p the solution to run against the problem's samples
     */
    public LocalProbeApp(final JavaProgram p) {
        this(
            p,
            new ContestResource(
                new PresetDriver(),
                new Location(
                    new ClientPath(),
                    new BaseUrl(),
                    new Port()
                ),
                new Session(
                    new PresetDriver(),
                    new Location(
                        new ClientPath(),
                        new BaseUrl(),
                        new Port()
                    ),
                    new Credentials(
                        new Login(),
                        new Password(),
                        new ContestId()
                    )
                )
            ),
            new PresetOut()
        );
    }

    /**
     * Creates an application that probes the given solution against the
     * samples of the problem identified by the solution file's marker,
     * using the supplied contest resource and output channel.
     *
     * @param p the solution to run against the problem's samples
     * @param r the contest resource to fetch the problem page from
     * @param o the output channel for the probe result
     */
    public LocalProbeApp(final JavaProgram p, final ContestResource r, final Out o) {
        this(new ProbingOfSolution(p, new PresetEngine(), r), o);
    }

    /**
     * Creates an application that runs the given probe and prints a success
     * message when it completes.
     *
     * @param p the local probe to perform
     * @param o the output channel for the probe result
     */
    public LocalProbeApp(final ProbingOfSolution p, final Out o) {
        this(
            new WritingOf(
                new Notice(
                    p,
                    new Green(
                        new Text.Of("Success: all local tests passed!")
                    )
                ),
                o
            )
        );
    }

    /**
     * Creates an application that delegates to the given effect.
     *
     * @param e the effect to delegate to
     */
    public LocalProbeApp(final Effect e) {
        this.src = e;
    }

    /**
     * Performs the local probe and writes its outcome through the configured
     * output channel.
     *
     * @throws org.ejavdge.error.InvariantViolation if the effect or output
     *         channel propagates a failure
     */
    @Override
    public void run() {
        this.src.perform();
    }
}

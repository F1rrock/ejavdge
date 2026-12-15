package org.ejavdge.web.driver.jdk.socket.connection;

import org.ejavdge.error.InvariantViolation;
import org.ejavdge.scalar.num.Num;
import org.ejavdge.scalar.num.NumAbout;
import org.ejavdge.scalar.num.NumOfText;
import org.ejavdge.scalar.text.Concat;
import org.ejavdge.scalar.text.Text;
import org.ejavdge.scalar.text.TextAbout;
import org.ejavdge.web.context.Location;
import org.ejavdge.web.media.Gist;

import java.io.IOException;
import java.net.Socket;

/**
 * The base {@link Connection} that opens plain TCP sockets to a host and port.
 * <p>
 * It can be used directly for HTTP or composed with a connection decorator
 * that adds TLS. The host and port can be supplied directly or derived from a
 * {@link Location}. Both values are evaluated when {@link #socket()} is called.
 */
public final class Inet implements Connection {

    /**
     * The host name of the endpoint, wrapped for diagnostics.
     */
    private final Text host;

    /**
     * The port number of the endpoint, wrapped for diagnostics.
     */
    private final Num port;

    /**
     * Creates a TCP socket source for the endpoint given by the {@link Location}.
     * <p>
     * The host and port are extracted from the location using the
     * {@link Location.Host} and {@link Location.Port} contexts, imprinted via
     * {@link Gist.ImprintOf}. The resulting host text is wrapped in
     * {@link TextAbout} with the subject {@code "host"}, and the resulting port
     * text is parsed into a number via {@link NumOfText} and wrapped in
     * {@link NumAbout} with the subject {@code "port"}.
     *
     * @param loc the location from which the host and port are extracted
     */
    public Inet(final Location loc) {
        this(
            new TextAbout(
                "host",
                new Concat(
                    new Gist.ImprintOf(
                        new Location.Host(loc)
                    )
                )
            ),
            new NumAbout(
                "port",
                new NumOfText(
                    new Concat(
                        new Gist.ImprintOf(
                            new Location.Port(loc)
                        )
                    )
                )
            )
        );
    }

    /**
     * Creates a TCP socket source for the given host and port.
     *
     * @param h the host name of the endpoint
     * @param p the port number of the endpoint
     */
    public Inet(final Text h, final Num p) {
        this.host = h;
        this.port = p;
    }

    /**
     * Opens a new plain TCP socket to this endpoint.
     * <p>
     * The host and port values are materialized via {@link Text#content()} and
     * {@link Num#value()} respectively, and a new {@link Socket} is created to
     * that address. An I/O error is wrapped in an {@link InvariantViolation}
     * with the underlying {@link IOException} as its cause.
     *
     * @return a newly opened socket connected to the endpoint
     * @throws InvariantViolation if the host or port cannot be materialized, or
     *         if the socket cannot be created due to an I/O error
     */
    @Override
    public Socket socket() throws InvariantViolation {
        try {
            return new Socket(
                this.host.content(),
                this.port.value()
            );
        } catch (final IOException e) {
            throw new InvariantViolation(
                "There is no connection to the server.\n",
                e
            );
        }
    }
}

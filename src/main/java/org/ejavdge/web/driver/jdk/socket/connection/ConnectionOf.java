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

import java.net.Socket;

/**
 * A {@link Connection} that selects the transport for a host and port.
 * <p>
 * The experimental HTTPS policy wraps a plain {@link Inet} connection in
 * {@link WithTls} for port {@code 443}. Other ports use plain TCP.
 * The host and port are evaluated when {@link #socket()} is called.
 */
public final class ConnectionOf implements Connection {

    /**
     * The target host, also used to verify the server's identity over TLS.
     */
    private final Text host;

    /**
     * The target port used to select the transport.
     */
    private final Num port;

    /**
     * Creates a connection for the host and port described by the location.
     *
     * @param loc the location that supplies the target host and port
     */
    public ConnectionOf(final Location loc) {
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
     * Creates a connection for the given host and port.
     *
     * @param h the target host
     * @param p the target port
     */
    public ConnectionOf(final Text h, final Num p) {
        this.host = h;
        this.port = p;
    }

    /**
     * Opens a socket using the transport selected for the target port.
     * <p>
     * The port is evaluated once and used both to select the transport and to
     * open the socket. For port {@code 443}, the TLS handshake completes before
     * this method returns. The caller is responsible for closing the socket.
     *
     * @return the connected socket
     * @throws InvariantViolation if the host or port cannot be obtained, the
     *         connection cannot be opened, or the TLS handshake fails
     */
    @Override
    public Socket socket() throws InvariantViolation {
        final var p = this.port.value();
        final var h = this.host.content();
        final var base = new Inet(new Text.Of(h), new Num.Of(p));
        if (p == 443) {
            return new WithTls(base, new Text.Of(h)).socket();
        } else {
            return base.socket();
        }
    }
}

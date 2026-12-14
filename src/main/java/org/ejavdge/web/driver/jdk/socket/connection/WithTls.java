package org.ejavdge.web.driver.jdk.socket.connection;

import org.ejavdge.error.InvariantViolation;
import org.ejavdge.scalar.text.Text;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.net.Socket;

/**
 * A {@link Connection} decorator that adds TLS to a connected socket.
 * <p>
 * The decorator uses the default JDK {@link SSLSocketFactory} and checks the
 * server certificate against the expected host name using HTTPS endpoint
 * identification. The TLS handshake completes before the socket is returned.
 */
public final class WithTls implements Connection {

    /**
     * The connection that supplies the underlying socket.
     */
    private final Connection origin;

    /**
     * The expected host name of the TLS server.
     */
    private final Text host;

    /**
     * Creates a TLS decorator for the given connection and server name.
     *
     * @param c the connection that supplies the underlying socket
     * @param h the expected host name of the TLS server
     */
    public WithTls(final Connection c, final Text h) {
        this.origin = c;
        this.host = h;
    }

    /**
     * Opens a connection and completes the TLS handshake before returning it.
     * <p>
     * Closing the returned socket also closes the underlying socket. If TLS
     * setup fails, this method closes the socket and preserves any closing
     * error as a suppressed exception on the original failure.
     *
     * @return the connected TLS socket
     * @throws InvariantViolation if the underlying connection cannot be opened,
     *         the host name cannot be obtained, or TLS setup fails
     */
    @Override
    public Socket socket() throws InvariantViolation {
        final var factory = (SSLSocketFactory) SSLSocketFactory.getDefault();
        var socket = this.origin.socket();
        try {
            final SSLSocket tls = (SSLSocket) factory.createSocket(
                socket, this.host.content(), socket.getPort(), true
            );
            socket = tls;
            final var parameters = tls.getSSLParameters();
            parameters.setEndpointIdentificationAlgorithm("HTTPS");
            tls.setSSLParameters(parameters);
            tls.startHandshake();
            return tls;
        } catch (final IOException | RuntimeException err) {
            try {
                socket.close();
            } catch (final IOException close) {
                err.addSuppressed(close);
            }
            throw new InvariantViolation(
                "There is no TLS connection to the server.\n",
                err
            );
        }
    }
}

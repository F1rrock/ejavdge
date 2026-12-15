package org.ejavdge.web.driver.jdk.socket;

import org.ejavdge.error.InvariantViolation;
import org.ejavdge.web.context.Location;
import org.ejavdge.web.driver.jdk.socket.connection.Connection;
import org.ejavdge.web.driver.jdk.socket.connection.ConnectionOf;
import org.ejavdge.web.spec.Request;

import java.io.IOException;
import java.io.InputStream;

/**
 * A single HTTP request-reply cycle over a connected socket.
 * <p>
 * This class obtains a connected socket from a {@link Connection}, writes
 * the raw {@link Request} bytes, and returns the response input stream.
 * A reply constructed from a {@link Location} uses {@link ConnectionOf} to
 * select the transport.
 * <p>
 * Note that the returned {@link InputStream} is backed by the socket. The
 * caller is responsible for consuming it and, eventually, closing it, which
 * will also close the underlying socket. The {@link BytesOfReply} adapter is
 * typically used to expose this stream as a stream of byte values for further
 * processing.
 */
public final class Reply {

    /**
     * The connection that supplies the socket for the request.
     */
    private final Connection connection;

    /**
     * The request to be sent over the socket.
     */
    private final Request req;

    /**
     * Creates a request-reply cycle using a {@link ConnectionOf} for the
     * given location.
     *
     * @param l the location of the target resource
     * @param r the request to send
     */
    public Reply(final Location l, final Request r) {
        this(new ConnectionOf(l), r);
    }

    /**
     * Creates a request-reply cycle using the given connection.
     *
     * @param c the connection that supplies the socket
     * @param r the request to send
     */
    public Reply(final Connection c, final Request r) {
        this.connection = c;
        this.req = r;
    }

    /**
     * Opens a socket connection, sends the request, and returns the input
     * stream for reading the response.
     * <p>
     * The method obtains a socket via {@link Connection#socket()}, writes and
     * flushes the request bytes, and returns the socket's input stream. Closing
     * the input stream closes the socket.
     * <p>
     * If an {@link IOException} occurs while writing the request or obtaining
     * the input stream, the method attempts to close the socket. If closing
     * also fails, the closing exception is suppressed on the original error,
     * and an {@link InvariantViolation} with the message
     * {@code "There is no socket to close.\n"} is thrown. Otherwise, an
     * {@link InvariantViolation} with the message
     * {@code "There is no valid resource.\n"} is thrown, wrapping the original
     * I/O error.
     *
     * @return an input stream for reading the response from the socket
     * @throws InvariantViolation if the socket cannot be opened, the request
     *         cannot be sent, or the input stream cannot be obtained
     */
    public InputStream stream() throws InvariantViolation {
        var socket = this.connection.socket();
        try {
            var out = socket.getOutputStream();
            out.write(this.req.bytes());
            out.flush();
            return socket.getInputStream();
        } catch (final IOException e) {
            try {
                socket.close();
            } catch (final IOException ex) {
                e.addSuppressed(ex);
                throw new InvariantViolation(
                    "There is no socket to close.\n",
                    e
                );
            }
            throw new InvariantViolation(
                "There is no valid resource.\n",
                e
            );
        }
    }
}

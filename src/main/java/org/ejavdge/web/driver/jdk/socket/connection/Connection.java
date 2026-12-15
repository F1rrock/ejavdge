package org.ejavdge.web.driver.jdk.socket.connection;

import org.ejavdge.error.InvariantViolation;

import java.net.Socket;

/**
 * A source of connected sockets for network requests.
 * <p>
 * An implementation can open a socket directly or wrap another
 * {@code Connection} to add a transport layer such as TLS.
 */
@FunctionalInterface
public interface Connection {

    /**
     * Opens a connection and returns a socket ready for reading and writing.
     * The caller is responsible for closing the returned socket.
     *
     * @return the connected socket
     * @throws InvariantViolation if the connection cannot be established
     */
    Socket socket() throws InvariantViolation;
}

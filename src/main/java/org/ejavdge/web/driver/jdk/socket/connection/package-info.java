/**
 * Connection sources for the JDK socket-based web driver.
 * <p>
 * {@link org.ejavdge.web.driver.jdk.socket.connection.Connection} provides a
 * connected {@link java.net.Socket} ready for reading and writing.
 * {@link org.ejavdge.web.driver.jdk.socket.connection.Inet} opens a plain TCP
 * socket to the target host and port.
 * {@link org.ejavdge.web.driver.jdk.socket.connection.WithTls} wraps a
 * {@code Connection} and completes a TLS handshake with HTTPS endpoint
 * identification before returning the socket.
 * <p>
 * {@link org.ejavdge.web.driver.jdk.socket.connection.ConnectionOf} selects
 * the transport for a target host and port. The experimental HTTPS policy
 * wraps {@code Inet} in {@code WithTls} on port {@code 443} and uses plain TCP
 * on other ports.
 * <p>
 * {@link org.ejavdge.web.driver.jdk.socket.Reply} uses a connected socket to
 * send the HTTP request and expose the response stream.
 */
package org.ejavdge.web.driver.jdk.socket.connection;

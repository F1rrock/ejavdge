/**
 * Connection sources for the JDK socket-based web driver.
 * <p>
 * {@link org.ejavdge.web.driver.jdk.socket.connection.Connection} provides a
 * connected {@link java.net.Socket} ready for reading and writing.
 * {@link org.ejavdge.web.driver.jdk.socket.connection.Inet} opens a plain TCP
 * socket to the target host and port. It can be used directly or wrapped by a
 * decorator that adds transport behavior such as TLS.
 * <p>
 * {@link org.ejavdge.web.driver.jdk.socket.Reply} uses the connected socket to
 * send the HTTP request and read the response.
 */
package org.ejavdge.web.driver.jdk.socket.connection;

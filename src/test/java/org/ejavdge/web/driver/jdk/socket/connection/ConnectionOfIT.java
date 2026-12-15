package org.ejavdge.web.driver.jdk.socket.connection;

import junit.framework.TestCase;
import org.ejavdge.error.InvariantViolation;
import org.ejavdge.scalar.num.Num;
import org.ejavdge.scalar.text.Text;
import org.ejavdge.web.context.Location;

import javax.net.ssl.SSLException;
import java.io.DataInputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.ServerSocket;
import java.net.SocketAddress;
import java.net.URI;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertArrayEquals;

public final class ConnectionOfIT extends TestCase {
    private static final String LOOPBACK = "127.0.0.1";
    private static final int HTTPS_PORT = 443;

    public void testExchangeOverPlainTcp() throws Exception {
        final var host = InetAddress.getLoopbackAddress();
        try (final var server = new ServerSocket(0, 1, host)) {
            server.setSoTimeout(5000);
            final var received = serve(() -> {
                try (final var peer = server.accept()) {
                    peer.setSoTimeout(5000);
                    final var value = peer.getInputStream().read();
                    peer.getOutputStream().write(42);
                    return value;
                }
            });
            try (
                final var socket = new ConnectionOf(
                    new Location(
                        new Text.Of("/new-client"),
                        new Text.Of(host.getHostAddress()),
                        new Num.Of(server.getLocalPort())
                    )
                ).socket()
            ) {
                socket.setSoTimeout(5000);
                socket.getOutputStream().write(17);
                assertEquals(42, socket.getInputStream().read());
            }
            assertEquals(17, received.get(5, TimeUnit.SECONDS).intValue());
        }
    }

    public void testSendTlsClientHelloOnPort443() throws Exception {
        final var previous = ProxySelector.getDefault();
        try (final var server = new ServerSocket(0, 1, InetAddress.getByName(LOOPBACK))) {
            server.setSoTimeout(5000);
            final var proxy = new Proxy(Proxy.Type.SOCKS, server.getLocalSocketAddress());
            final var hello = serve(() -> readHandshakeType(server));
            ProxySelector.setDefault(new ProxySelector() {
                @Override
                public List<Proxy> select(final URI uri) {
                    if ("socket".equals(uri.getScheme()) && LOOPBACK.equals(uri.getHost())
                        && uri.getPort() == HTTPS_PORT) {
                        return List.of(proxy);
                    }
                    return previous.select(uri);
                }

                @Override
                public void connectFailed(
                    final URI uri, final SocketAddress address, final IOException error
                ) {
                    previous.connectFailed(uri, address, error);
                }
            });
            try {
                new ConnectionOf(
                    new Text.Of(LOOPBACK),
                    new Num.Of(HTTPS_PORT)
                ).socket().close();
                fail("Expected ConnectionOf to start TLS on port 443");
            } catch (final InvariantViolation err) {
                assertEquals("ClientHello handshake type", 1, hello.get(5, TimeUnit.SECONDS).intValue());
                assertTrue(
                    "Expected a failed TLS handshake, got " + err.getCause(),
                    err.getCause() instanceof SSLException
                );
            }
        } finally {
            ProxySelector.setDefault(previous);
        }
    }

    private static int readHandshakeType(final ServerSocket server) throws IOException {
        try (final var peer = server.accept()) {
            peer.setSoTimeout(5000);
            final var in = new DataInputStream(peer.getInputStream());
            final var out = peer.getOutputStream();
            assertEquals("SOCKS version", 5, in.readUnsignedByte());
            in.readNBytes(in.readUnsignedByte());
            out.write(new byte[] {5, 0});
            assertArrayEquals(
                "Expected SOCKS5 CONNECT to 127.0.0.1",
                new byte[]{5, 1, 0, 1, 127, 0, 0, 1}, in.readNBytes(8)
            );
            assertEquals("SOCKS destination port", HTTPS_PORT, in.readUnsignedShort());
            out.write(new byte[] {5, 0, 0, 1, 127, 0, 0, 1, 0, 0});
            assertEquals("TLS handshake record", 22, in.readUnsignedByte());
            in.readUnsignedShort();
            final int length = in.readUnsignedShort();
            final var handshake = in.readNBytes(length);
            assertEquals("TLS handshake record size", length, handshake.length);
            assertTrue("Expected a handshake type", length > 0);
            out.write(new byte[] {21, 3, 3, 0, 2, 2, 40});
            return Byte.toUnsignedInt(handshake[0]);
        }
    }

    private static <T> FutureTask<T> serve(final Callable<T> operation) {
        final var result = new FutureTask<>(operation);
        final var thread = new Thread(result);
        thread.setDaemon(true);
        thread.start();
        return result;
    }
}

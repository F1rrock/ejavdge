package org.ejavdge.web.driver.jdk.socket.connection;

import junit.framework.TestCase;
import org.ejavdge.error.InvariantViolation;
import org.ejavdge.scalar.num.Num;
import org.ejavdge.scalar.text.Text;

import javax.net.ssl.KeyManager;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLException;
import javax.net.ssl.SSLHandshakeException;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import java.io.IOException;
import java.net.InetAddress;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.SecureRandom;
import java.security.cert.CertificateException;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

public final class WithTlsIT extends TestCase {
    private static final String HOST = "localhost";
    private static final String STORE_PASSWORD = "changeit";
    private static final int TIMEOUT_SECONDS = 5;

    public void testExchangeOverTls() throws Exception {
        final var keys = keys();
        final var previous = SSLContext.getDefault();
        final var request = "GET / HTTP/1.1\r\nHost: localhost\r\n\r\n";
        final var response = "HTTP/1.1 200 OK\r\nContent-Length: 5\r\n\r\nHello";
        final var requestBytes = request.getBytes(StandardCharsets.US_ASCII);
        try (final var server = server(keys)) {
            SSLContext.setDefault(trust(keys));
            final var received = serve(() -> {
                try (final var peer = server.accept()) {
                    peer.setSoTimeout(TIMEOUT_SECONDS * 1000);
                    final var bytes = peer.getInputStream().readNBytes(requestBytes.length);
                    final var out = peer.getOutputStream();
                    out.write(response.getBytes(StandardCharsets.US_ASCII));
                    out.flush();
                    return new String(bytes, StandardCharsets.US_ASCII);
                }
            });
            try (final var socket = connection(server, HOST).socket()) {
                socket.setSoTimeout(TIMEOUT_SECONDS * 1000);
                final var out = socket.getOutputStream();
                out.write(requestBytes);
                out.flush();
                assertEquals(response, new String(
                    socket.getInputStream().readAllBytes(),
                    StandardCharsets.US_ASCII
                ));
            }
            assertEquals(request, received.get(TIMEOUT_SECONDS, TimeUnit.SECONDS));
        } finally {
            SSLContext.setDefault(previous);
        }
    }

    public void testRejectMismatchedHost() throws Exception {
        final var keys = keys();
        final var previous = SSLContext.getDefault();
        final var host = "different.invalid";
        try (final var server = server(keys)) {
            SSLContext.setDefault(trust(keys));
            final var rejected = serve(() -> {
                try (final var peer = (SSLSocket) server.accept()) {
                    peer.setSoTimeout(TIMEOUT_SECONDS * 1000);
                    try {
                        peer.startHandshake();
                        return false;
                    } catch (final SSLException | SocketException err) {
                        return true;
                    }
                }
            });
            try {
                connection(server, host).socket().close();
                fail("Expected the TLS handshake to reject the mismatched host");
            } catch (final InvariantViolation err) {
                final var cause = err.getCause();
                assertTrue(cause instanceof SSLHandshakeException);
                assertTrue(cause.getCause() instanceof CertificateException);
                assertTrue(cause.getMessage().contains(host));
            }
            assertTrue(rejected.get(TIMEOUT_SECONDS, TimeUnit.SECONDS));
        } finally {
            SSLContext.setDefault(previous);
        }
    }

    private static KeyStore keys() throws GeneralSecurityException, IOException {
        final var keys = KeyStore.getInstance("PKCS12");
        try (final var input = WithTlsIT.class.getResourceAsStream("/tls/localhost.p12")) {
            assertNotNull("Missing localhost TLS test fixture", input);
            keys.load(input, STORE_PASSWORD.toCharArray());
        }
        return keys;
    }

    private static SSLContext trust(final KeyStore keys) throws GeneralSecurityException {
        final var managers = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        managers.init(keys);
        final var context = SSLContext.getInstance("TLS");
        context.init(new KeyManager[0], managers.getTrustManagers(), new SecureRandom());
        return context;
    }

    private static SSLServerSocket server(final KeyStore keys)
        throws GeneralSecurityException, IOException {
        final var managers = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        managers.init(keys, STORE_PASSWORD.toCharArray());
        final var context = SSLContext.getInstance("TLS");
        context.init(managers.getKeyManagers(), new TrustManager[0], new SecureRandom());
        final var socket = (SSLServerSocket) context.getServerSocketFactory().createServerSocket(
            0, 1, InetAddress.getLoopbackAddress()
        );
        socket.setSoTimeout(TIMEOUT_SECONDS * 1000);
        return socket;
    }

    private static Connection connection(final SSLServerSocket server, final String host) {
        return new WithTls(
            new Inet(
                new Text.Of(server.getInetAddress().getHostAddress()),
                new Num.Of(server.getLocalPort())
            ),
            new Text.Of(host)
        );
    }

    private static <T> FutureTask<T> serve(final Callable<T> operation) {
        final var result = new FutureTask<>(operation);
        final var thread = new Thread(result);
        thread.setDaemon(true);
        thread.start();
        return result;
    }
}

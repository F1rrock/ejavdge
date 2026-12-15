package org.ejavdge.web.driver.jdk.socket;

import junit.framework.TestCase;
import org.ejavdge.error.InvariantViolation;
import org.ejavdge.scalar.bytes.Bytes;
import org.ejavdge.web.spec.Request;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertThrows;

public final class ReplyTest extends TestCase {
    private static final String REQUEST = "GET / HTTP/1.1\r\nHost: localhost\r\n\r\n";

    public void testSendRequestAndReturnResponseStream() throws IOException {
        final var response = new ByteArrayInputStream(
            "HTTP/1.1 200 OK\r\n\r\nHello".getBytes(StandardCharsets.US_ASCII)
        );
        final var flushed = new AtomicBoolean();
        final var output = new ByteArrayOutputStream() {
            @Override
            public void flush() {
                flushed.set(true);
            }
        };
        final var socket = new Socket() {
            @Override
            public OutputStream getOutputStream() {
                return output;
            }

            @Override
            public InputStream getInputStream() {
                assertArrayEquals(REQUEST.getBytes(StandardCharsets.US_ASCII), output.toByteArray());
                assertTrue("Expected Reply to flush the request", flushed.get());
                return response;
            }
        };
        try (socket; final var stream = new Reply(() -> socket, request()).stream()) {
            assertSame(response, stream);
        }
    }

    public void testPropagateConnectionFailure() {
        final var failure = new InvariantViolation("There is no connection to the server.");
        final var reply = new Reply(
            () -> {
                throw failure;
            },
            request()
        );
        assertSame(failure, assertThrows(InvariantViolation.class, reply::stream));
    }

    public void testCloseSocketWhenWriteFails() throws IOException {
        final var write = new IOException("Cannot write the request.");
        try (final var socket = new SocketWithFailingWrite(write)) {
            final var reply = new Reply(() -> socket, request());
            final var failure = assertThrows(InvariantViolation.class, reply::stream);
            assertSame(write, failure.getCause());
            assertTrue("Expected Reply to close the socket", socket.isClosed());
        }
    }

    public void testSuppressCloseFailure() throws IOException {
        final var write = new IOException("Cannot write the request.");
        final var close = new IOException("Cannot close the socket.");
        try (final var socket = new SocketWithFailingWrite(write) {
            @Override
            public void close() throws IOException {
                if (this.isClosed()) {
                    return;
                }
                super.close();
                throw close;
            }
        }) {
            final var reply = new Reply(() -> socket, request());
            final var failure = assertThrows(InvariantViolation.class, reply::stream);
            assertSame(write, failure.getCause());
            assertArrayEquals(new Throwable[]{close}, write.getSuppressed());
        }
    }

    private static Request request() {
        return new Request(new Bytes.Of(REQUEST.getBytes(StandardCharsets.US_ASCII)));
    }

    private static class SocketWithFailingWrite extends Socket {
        private final IOException failure;

        SocketWithFailingWrite(final IOException err) {
            this.failure = err;
        }

        @Override
        public OutputStream getOutputStream() {
            return new OutputStream() {
                @Override
                public void write(final int b) throws IOException {
                    throw SocketWithFailingWrite.this.failure;
                }
            };
        }
    }
}

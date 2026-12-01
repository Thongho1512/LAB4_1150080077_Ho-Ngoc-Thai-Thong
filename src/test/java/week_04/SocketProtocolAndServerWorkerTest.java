package week_04;

import static org.junit.jupiter.api.Assertions.*;

import java.io.EOFException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

class SocketProtocolAndServerWorkerTest {

    private static int findFreePort() throws Exception {
        try (ServerSocket ss = new ServerSocket(0)) {
            return ss.getLocalPort();
        }
    }

    @Test
    void socketProtocolHandshakeAndEncryptedMessageExchange() throws Exception {
        try (ServerSocket ss = new ServerSocket(0)) {
            int port = ss.getLocalPort();
            CompletableFuture<SocketProtocol.Channel> serverFuture = CompletableFuture.supplyAsync(() -> {
                try {
                    Socket accepted = ss.accept();
                    return SocketProtocol.server(accepted);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });

            try (Socket clientSocket = new Socket("127.0.0.1", port);
                 SocketProtocol.Channel clientChannel = SocketProtocol.client(clientSocket);
                 SocketProtocol.Channel serverChannel = serverFuture.get(15, TimeUnit.SECONDS)) {

                assertEquals(serverChannel.keyFingerprint(), clientChannel.keyFingerprint());

                String msg = "Xin chào Lab 4 ✓";
                String sentCipher = clientChannel.send(msg);
                String receivedPlain = serverChannel.receive();

                assertEquals(msg, receivedPlain);
                assertEquals(sentCipher, serverChannel.lastCiphertext);
                assertNotEquals(msg, serverChannel.lastCiphertext);

                clientChannel.close();
                assertThrows(EOFException.class, serverChannel::receive);
            }
        }
    }

    @Test
    void sendRejectsMessageOver16000Bytes() throws Exception {
        try (ServerSocket ss = new ServerSocket(0)) {
            int port = ss.getLocalPort();
            CompletableFuture<SocketProtocol.Channel> serverFuture = CompletableFuture.supplyAsync(() -> {
                try {
                    return SocketProtocol.server(ss.accept());
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });

            try (Socket clientSocket = new Socket("127.0.0.1", port);
                 SocketProtocol.Channel clientChannel = SocketProtocol.client(clientSocket);
                 SocketProtocol.Channel serverChannel = serverFuture.get(15, TimeUnit.SECONDS)) {

                String oversized = "a".repeat(16001);
                IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                        () -> clientChannel.send(oversized));
                assertTrue(ex.getMessage().contains("16 000"));
            }
        }
    }

    @Test
    void serverWorkerStartStopLogAndPortConflict() throws Exception {
        int port = findFreePort();
        BlockingQueue<String> logs = new LinkedBlockingQueue<>();
        ServerWorker worker = new ServerWorker(port, logs::add);
        worker.start();
        try {
            assertTrue(worker.isRunning());
            String firstLog = logs.poll(3, TimeUnit.SECONDS);
            assertNotNull(firstLog);
            assertTrue(firstLog.contains(String.valueOf(port)));

            ServerWorker conflict = new ServerWorker(port, msg -> {});
            assertThrows(Exception.class, conflict::start);

            try (Socket s = new Socket("127.0.0.1", port);
                 SocketProtocol.Channel ch = SocketProtocol.client(s)) {
                ch.send("Hello Worker");
            }

            boolean sawCipher = false;
            boolean sawPlain = false;
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
            while (System.nanoTime() < deadline && !(sawCipher && sawPlain)) {
                String line = logs.poll(500, TimeUnit.MILLISECONDS);
                if (line == null) {
                    continue;
                }
                if (line.startsWith("Ciphertext: ")) {
                    sawCipher = true;
                }
                if (line.equals("Plaintext : Hello Worker")) {
                    sawPlain = true;
                }
            }
            assertTrue(sawCipher, "Expected Ciphertext log line");
            assertTrue(sawPlain, "Expected Plaintext log line");
        } finally {
            worker.stop();
            assertFalse(worker.isRunning());
        }
    }
}

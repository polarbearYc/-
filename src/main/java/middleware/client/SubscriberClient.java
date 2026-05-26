package middleware.client;

import middleware.common.JsonUtil;
import middleware.common.Message;
import middleware.common.MessageType;

import java.io.BufferedReader;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;

public class SubscriberClient implements Closeable {
    private final String clientId;
    private final Socket socket;
    private final PrintWriter writer;
    private final BufferedReader reader;
    private volatile boolean running = true;
    private Thread listenerThread;

    public SubscriberClient(String host, int port, String clientId) throws IOException {
        this.clientId = clientId;
        this.socket = new Socket(host, port);
        this.writer = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
        this.reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
    }

    public void subscribe(String topic, EventListener listener) {
        Message subscribeMessage = new Message(MessageType.SUBSCRIBE, topic, clientId);
        writer.println(JsonUtil.toJson(subscribeMessage));
        listenerThread = new Thread(() -> listen(listener), clientId + "-listener");
        listenerThread.start();
    }

    public void awaitMessages() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        latch.await();
    }

    private void listen(EventListener listener) {
        try {
            String line;
            while (running && (line = reader.readLine()) != null) {
                Message message = JsonUtil.fromJson(line);
                if (MessageType.PUBLISH.name().equals(message.getType())) {
                    listener.onEvent(message);
                } else if (MessageType.ACK.name().equals(message.getType())) {
                    if (!Boolean.getBoolean("middleware.quiet")) {
                        System.out.printf("[%s] %s%n", clientId, message.getPayload());
                    }
                } else {
                    System.out.printf("[%s] broker message: %s%n", clientId, message);
                }
            }
        } catch (IOException e) {
            if (running) {
                System.out.printf("[%s] connection closed: %s%n", clientId, e.getMessage());
            }
        }
    }

    @Override
    public void close() throws IOException {
        running = false;
        socket.close();
        if (listenerThread != null) {
            listenerThread.interrupt();
        }
    }
}

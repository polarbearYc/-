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

public class PublisherClient implements Closeable {
    private final Socket socket;
    private final PrintWriter writer;
    private final BufferedReader reader;

    public PublisherClient(String host, int port) throws IOException {
        this.socket = new Socket(host, port);
        this.writer = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
        this.reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
    }

    public Message publish(String topic, String payload) throws IOException {
        Message message = new Message(MessageType.PUBLISH, topic, payload);
        writer.println(JsonUtil.toJson(message));
        if (!Boolean.getBoolean("middleware.quiet")) {
            System.out.printf("[Publisher] publish topic: %s payload: %s%n", topic, payload);
        }
        String ack = reader.readLine();
        return ack == null ? null : JsonUtil.fromJson(ack);
    }

    @Override
    public void close() throws IOException {
        socket.close();
    }
}

package middleware.broker;

import middleware.common.JsonUtil;
import middleware.common.Message;
import middleware.common.MessageType;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.BlockingQueue;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final BlockingQueue<Message> messageQueue;
    private final SubscriptionManager subscriptionManager;

    public ClientHandler(Socket socket, BlockingQueue<Message> messageQueue, SubscriptionManager subscriptionManager) {
        this.socket = socket;
        this.messageQueue = messageQueue;
        this.subscriptionManager = subscriptionManager;
    }

    @Override
    public void run() {
        ClientConnection connection = null;
        try (
                BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                PrintWriter writer = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8)
        ) {
            connection = new ClientConnection(socket, writer);
            String line;
            while ((line = reader.readLine()) != null) {
                handleMessage(line, connection);
            }
        } catch (IOException e) {
            if (!Boolean.getBoolean("middleware.quiet")) {
                System.out.printf("[Broker] client connection closed: %s%n", e.getMessage());
            }
        } finally {
            if (connection != null) {
                subscriptionManager.unsubscribeAll(connection);
                connection.close();
                if (!Boolean.getBoolean("middleware.quiet")) {
                    System.out.printf("[Broker] cleaned subscriber connection: %s%n", connection.getClientId());
                }
            }
        }
    }

    private void handleMessage(String json, ClientConnection connection) {
        try {
            Message message = JsonUtil.fromJson(json);
            MessageType type = message.getMessageType();
            switch (type) {
                case SUBSCRIBE:
                    connection.setClientId(message.getPayload());
                    subscriptionManager.subscribe(message.getTopic(), connection);
                    if (!Boolean.getBoolean("middleware.quiet")) {
                        System.out.printf("[Broker] %s subscribed topic: %s%n", connection.getClientId(), message.getTopic());
                    }
                    connection.send(new Message(MessageType.ACK, message.getTopic(), "subscribe success"));
                    break;
                case PUBLISH:
                    messageQueue.offer(message);
                    if (!Boolean.getBoolean("middleware.quiet")) {
                        System.out.printf("[Broker] received message topic: %s payload: %s%n", message.getTopic(), message.getPayload());
                    }
                    connection.send(new Message(MessageType.ACK, message.getTopic(), "publish success"));
                    break;
                case HEARTBEAT:
                    connection.updateHeartbeat();
                    connection.send(new Message(MessageType.ACK, message.getTopic(), "heartbeat success"));
                    break;
                default:
                    connection.send(new Message(MessageType.ERROR, message.getTopic(), "unsupported type: " + type));
                    break;
            }
        } catch (Exception e) {
            connection.send(new Message(MessageType.ERROR, "", "bad message: " + e.getMessage()));
        }
    }
}

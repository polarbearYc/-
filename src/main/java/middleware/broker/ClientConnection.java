package middleware.broker;

import middleware.common.JsonUtil;
import middleware.common.Message;

import java.io.PrintWriter;
import java.net.Socket;
import java.util.Objects;
import java.util.UUID;

public class ClientConnection {
    private final String connectionId = UUID.randomUUID().toString();
    private String clientId;
    private final Socket socket;
    private final PrintWriter writer;
    private volatile long lastHeartbeatTime = System.currentTimeMillis();

    public ClientConnection(Socket socket, PrintWriter writer) {
        this.socket = socket;
        this.writer = writer;
    }

    public String getConnectionId() {
        return connectionId;
    }

    public String getClientId() {
        return clientId == null || clientId.isBlank() ? connectionId : clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public long getLastHeartbeatTime() {
        return lastHeartbeatTime;
    }

    public void updateHeartbeat() {
        this.lastHeartbeatTime = System.currentTimeMillis();
    }

    public boolean send(Message message) {
        synchronized (writer) {
            writer.println(JsonUtil.toJson(message));
            return !writer.checkError();
        }
    }

    public void close() {
        try {
            socket.close();
        } catch (Exception ignored) {
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ClientConnection)) {
            return false;
        }
        ClientConnection that = (ClientConnection) o;
        return Objects.equals(connectionId, that.connectionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(connectionId);
    }
}

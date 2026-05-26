package middleware.broker;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class SubscriptionManager {
    private final ConcurrentHashMap<String, CopyOnWriteArrayList<ClientConnection>> subscriptions = new ConcurrentHashMap<>();

    public void subscribe(String topic, ClientConnection connection) {
        subscriptions.computeIfAbsent(topic, key -> new CopyOnWriteArrayList<>()).addIfAbsent(connection);
    }

    public void unsubscribe(String topic, ClientConnection connection) {
        CopyOnWriteArrayList<ClientConnection> connections = subscriptions.get(topic);
        if (connections == null) {
            return;
        }
        connections.remove(connection);
        if (connections.isEmpty()) {
            subscriptions.remove(topic, connections);
        }
    }

    public void unsubscribeAll(ClientConnection connection) {
        for (String topic : subscriptions.keySet()) {
            unsubscribe(topic, connection);
        }
    }

    public List<ClientConnection> getSubscribers(String topic) {
        CopyOnWriteArrayList<ClientConnection> connections = subscriptions.get(topic);
        if (connections == null) {
            return List.of();
        }
        return new ArrayList<>(connections);
    }

    public Map<String, CopyOnWriteArrayList<ClientConnection>> snapshot() {
        return Map.copyOf(subscriptions);
    }
}

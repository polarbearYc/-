package middleware.broker;

import middleware.common.Message;

import java.util.List;
import java.util.concurrent.BlockingQueue;

public class MessageDispatcher implements Runnable {
    private final BlockingQueue<Message> messageQueue;
    private final SubscriptionManager subscriptionManager;
    private volatile boolean running = true;

    public MessageDispatcher(BlockingQueue<Message> messageQueue, SubscriptionManager subscriptionManager) {
        this.messageQueue = messageQueue;
        this.subscriptionManager = subscriptionManager;
    }

    public void stop() {
        running = false;
    }

    @Override
    public void run() {
        while (running || !messageQueue.isEmpty()) {
            try {
                Message message = messageQueue.take();
                dispatch(message);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private void dispatch(Message message) {
        List<ClientConnection> subscribers = subscriptionManager.getSubscribers(message.getTopic());
        if (!Boolean.getBoolean("middleware.quiet")) {
            System.out.printf("[Broker] dispatch topic: %s to %d subscribers%n", message.getTopic(), subscribers.size());
        }
        for (ClientConnection subscriber : subscribers) {
            boolean sent = subscriber.send(message);
            if (!sent) {
                if (!Boolean.getBoolean("middleware.quiet")) {
                    System.out.printf("[Broker] remove disconnected subscriber: %s%n", subscriber.getClientId());
                }
                subscriptionManager.unsubscribe(message.getTopic(), subscriber);
                subscriber.close();
            }
        }
    }
}

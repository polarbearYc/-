package middleware.demo;

import middleware.broker.BrokerServer;
import middleware.client.SubscriberClient;
import middleware.common.Message;

public class LogSubscriber {
    public static void main(String[] args) throws Exception {
        SubscriberClient subscriber = new SubscriberClient("127.0.0.1", BrokerServer.DEFAULT_PORT, "LogService");
        subscriber.subscribe("book.borrowed", LogSubscriber::onEvent);
        subscriber.awaitMessages();
    }

    public static void onEvent(Message message) {
        System.out.printf("[LogService] 记录借阅日志，topic=%s，payload=%s%n", message.getTopic(), message.getPayload());
    }
}

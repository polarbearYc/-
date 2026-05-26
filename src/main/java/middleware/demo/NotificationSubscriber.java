package middleware.demo;

import middleware.broker.BrokerServer;
import middleware.client.SubscriberClient;
import middleware.common.Message;

public class NotificationSubscriber {
    public static void main(String[] args) throws Exception {
        SubscriberClient subscriber = new SubscriberClient("127.0.0.1", BrokerServer.DEFAULT_PORT, "NotificationService");
        subscriber.subscribe("book.borrowed", NotificationSubscriber::onEvent);
        subscriber.awaitMessages();
    }

    public static void onEvent(Message message) {
        System.out.printf("[NotificationService] 发送借书通知，事件内容：%s，延迟：%d ms%n",
                message.getPayload(), System.currentTimeMillis() - message.getTimestamp());
    }
}

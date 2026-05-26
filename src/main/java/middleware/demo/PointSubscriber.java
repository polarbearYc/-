package middleware.demo;

import middleware.broker.BrokerServer;
import middleware.client.SubscriberClient;
import middleware.common.Message;

public class PointSubscriber {
    public static void main(String[] args) throws Exception {
        SubscriberClient subscriber = new SubscriberClient("127.0.0.1", BrokerServer.DEFAULT_PORT, "PointService");
        subscriber.subscribe("book.borrowed", PointSubscriber::onEvent);
        subscriber.awaitMessages();
    }

    public static void onEvent(Message message) {
        System.out.printf("[PointService] 增加用户积分，事件内容：%s%n", message.getPayload());
    }
}

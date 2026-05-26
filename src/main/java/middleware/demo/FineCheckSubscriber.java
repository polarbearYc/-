package middleware.demo;

import middleware.broker.BrokerServer;
import middleware.client.SubscriberClient;
import middleware.common.Message;

public class FineCheckSubscriber {
    public static void main(String[] args) throws Exception {
        SubscriberClient subscriber = new SubscriberClient("127.0.0.1", BrokerServer.DEFAULT_PORT, "FineCheckService");
        subscriber.subscribe("book.returned", FineCheckSubscriber::onEvent);
        subscriber.awaitMessages();
    }

    public static void onEvent(Message message) {
        System.out.printf("[FineCheckService] 检查是否逾期并生成罚款，事件内容：%s%n", message.getPayload());
    }
}

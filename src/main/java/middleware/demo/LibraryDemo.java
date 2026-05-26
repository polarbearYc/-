package middleware.demo;

import middleware.broker.BrokerServer;
import middleware.client.PublisherClient;
import middleware.client.SubscriberClient;
import middleware.common.JsonUtil;

public class LibraryDemo {
    public static void main(String[] args) throws Exception {
        BrokerServer brokerServer = new BrokerServer(BrokerServer.DEFAULT_PORT);
        Thread brokerThread = new Thread(() -> {
            try {
                brokerServer.start();
            } catch (Exception e) {
                if (!Thread.currentThread().isInterrupted()) {
                    e.printStackTrace();
                }
            }
        }, "broker-server");
        brokerThread.start();

        Thread.sleep(300);
        SubscriberClient notification = new SubscriberClient("127.0.0.1", BrokerServer.DEFAULT_PORT, "NotificationService");
        SubscriberClient log = new SubscriberClient("127.0.0.1", BrokerServer.DEFAULT_PORT, "LogService");
        SubscriberClient point = new SubscriberClient("127.0.0.1", BrokerServer.DEFAULT_PORT, "PointService");
        notification.subscribe("book.borrowed", NotificationSubscriber::onEvent);
        log.subscribe("book.borrowed", LogSubscriber::onEvent);
        point.subscribe("book.borrowed", PointSubscriber::onEvent);

        Thread.sleep(300);
        String payload = JsonUtil.object(
                "readerId", "R001",
                "bookId", "B001",
                "title", "数据库系统",
                "borrowTime", "2026-05-26 10:00:00"
        );
        try (PublisherClient publisher = new PublisherClient("127.0.0.1", BrokerServer.DEFAULT_PORT)) {
            publisher.publish("book.borrowed", payload);
        }

        Thread.sleep(800);
        notification.close();
        log.close();
        point.close();
        brokerServer.stop();
    }
}

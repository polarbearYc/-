package middleware.demo;

import middleware.broker.BrokerServer;
import middleware.client.PublisherClient;
import middleware.common.JsonUtil;

public class BookReturnPublisher {
    public static void main(String[] args) throws Exception {
        String payload = JsonUtil.object(
                "readerId", "R001",
                "bookId", "B001",
                "title", "数据库系统",
                "returnTime", "2026-05-26 16:30:00"
        );
        try (PublisherClient publisher = new PublisherClient("127.0.0.1", BrokerServer.DEFAULT_PORT)) {
            publisher.publish("book.returned", payload);
        }
    }
}

package middleware.test;

import middleware.broker.BrokerServer;
import middleware.client.PublisherClient;
import middleware.client.SubscriberClient;
import middleware.common.JsonUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class PerformanceTest {
    private static final String HOST = "127.0.0.1";
    private static final int PORT = 6001;
    private static final String TOPIC = "perf.test";

    public static void main(String[] args) throws Exception {
        System.setProperty("middleware.quiet", "true");
        BrokerServer brokerServer = new BrokerServer(PORT);
        Thread brokerThread = new Thread(() -> {
            try {
                brokerServer.start();
            } catch (Exception e) {
                if (!Thread.currentThread().isInterrupted()) {
                    e.printStackTrace();
                }
            }
        }, "perf-broker");
        brokerThread.start();
        Thread.sleep(300);

        runCase(1000, 1);
        runCase(5000, 3);
        runCase(10000, 5);

        brokerServer.stop();
    }

    private static void runCase(int messageCount, int subscriberCount) throws Exception {
        CountDownLatch latch = new CountDownLatch(messageCount * subscriberCount);
        List<Long> latencies = Collections.synchronizedList(new ArrayList<>());
        List<SubscriberClient> subscribers = new ArrayList<>();
        for (int i = 1; i <= subscriberCount; i++) {
            SubscriberClient subscriber = new SubscriberClient(HOST, PORT, "PerfSubscriber-" + i);
            subscriber.subscribe(TOPIC, message -> {
                latencies.add(System.currentTimeMillis() - message.getTimestamp());
                latch.countDown();
            });
            subscribers.add(subscriber);
        }
        Thread.sleep(300);

        long started = System.currentTimeMillis();
        try (PublisherClient publisher = new PublisherClient(HOST, PORT)) {
            for (int i = 1; i <= messageCount; i++) {
                String payload = JsonUtil.object("sequence", String.valueOf(i), "content", "performance-message");
                publisher.publish(TOPIC, payload);
            }
        }
        boolean completed = latch.await(30, TimeUnit.SECONDS);
        long elapsed = Math.max(1, System.currentTimeMillis() - started);

        long min = latencies.stream().mapToLong(Long::longValue).min().orElse(0);
        long max = latencies.stream().mapToLong(Long::longValue).max().orElse(0);
        double avg = latencies.stream().mapToLong(Long::longValue).average().orElse(0);
        double throughput = messageCount * 1000.0 / elapsed;

        System.out.printf("[Performance] messages=%d subscribers=%d received=%d completed=%s elapsed=%d ms throughput=%.2f msg/s avgLatency=%.2f ms min=%d ms max=%d ms%n",
                messageCount, subscriberCount, latencies.size(), completed, elapsed, throughput, avg, min, max);

        for (SubscriberClient subscriber : subscribers) {
            subscriber.close();
        }
        Thread.sleep(200);
    }
}

# Simple Message Middleware

本项目是《软件架构与中间件》实验一的必做部分实现：使用 Java 原生 Socket、多线程、`LinkedBlockingQueue` 和 `ConcurrentHashMap` 手写单机版简易消息中间件。

## 架构说明

系统采用事件驱动架构（EDA）和发布/订阅模式（Pub/Sub）。生产者只向 topic 发布事件，不直接调用任何消费者；消费者只订阅 topic 并处理 Broker 推送的消息；Broker 负责接收、缓存、路由和分发消息。

核心链路：

```text
Publisher -> BrokerServer -> BlockingQueue -> MessageDispatcher -> Subscriber
```

## 主要类

- `middleware.broker.BrokerServer`：监听端口，接收客户端连接，启动分发线程。
- `middleware.broker.ClientHandler`：处理客户端的 `SUBSCRIBE`、`PUBLISH`、`HEARTBEAT` 消息。
- `middleware.broker.SubscriptionManager`：维护 topic 与订阅者连接的映射关系。
- `middleware.broker.MessageDispatcher`：从阻塞队列取消息并按 topic 分发。
- `middleware.client.PublisherClient`：生产者客户端。
- `middleware.client.SubscriberClient`：消费者客户端，收到事件后回调 `EventListener.onEvent()`。
- `middleware.demo.*`：图书借阅系统演示。
- `middleware.test.PerformanceTest`：吞吐率和延迟测试。

## 编译

```bash
mvn -q package
```

## 一键演示

```bash
mvn -q package
java -cp target/classes middleware.demo.LibraryDemo
```

## 多进程演示

先启动 Broker：

```bash
java -cp target/classes middleware.broker.BrokerServer
```

分别启动三个订阅者：

```bash
java -cp target/classes middleware.demo.NotificationSubscriber
java -cp target/classes middleware.demo.LogSubscriber
java -cp target/classes middleware.demo.PointSubscriber
```

再启动发布者：

```bash
java -cp target/classes middleware.demo.BookBorrowPublisher
```

预期效果：`book.borrowed` 事件会被 Broker 路由给通知服务、日志服务和积分服务。

## 性能测试

```bash
java -cp target/classes middleware.test.PerformanceTest
```

测试用例包括：

| 消息数量 | 订阅者数量 |
| ---: | ---: |
| 1000 | 1 |
| 5000 | 3 |
| 10000 | 5 |

输出会包含总耗时、吞吐率、平均延迟、最小延迟和最大延迟。

## 约束说明

本项目没有使用 RabbitMQ、Kafka、RocketMQ、Redis Pub/Sub、Spring Boot、Spring Cloud Stream 或任何成熟消息中间件客户端。消息中间件的注册、订阅、发布、缓存、路由、分发和连接管理逻辑均为手写。

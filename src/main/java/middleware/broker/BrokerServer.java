package middleware.broker;

import middleware.common.Message;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;

public class BrokerServer {
    public static final int DEFAULT_PORT = 5000;

    private final int port;
    private final BlockingQueue<Message> messageQueue = new LinkedBlockingQueue<>();
    private final SubscriptionManager subscriptionManager = new SubscriptionManager();
    private final ExecutorService clientExecutor = Executors.newCachedThreadPool();
    private final MessageDispatcher dispatcher = new MessageDispatcher(messageQueue, subscriptionManager);
    private volatile boolean running;
    private ServerSocket serverSocket;
    private Thread dispatcherThread;

    public BrokerServer(int port) {
        this.port = port;
    }

    public void start() throws IOException {
        running = true;
        serverSocket = new ServerSocket(port);
        dispatcherThread = new Thread(dispatcher, "message-dispatcher");
        dispatcherThread.start();
        if (!Boolean.getBoolean("middleware.quiet")) {
            System.out.printf("[Broker] BrokerServer started on port %d%n", port);
        }
        while (running) {
            try {
                Socket clientSocket = serverSocket.accept();
                if (!Boolean.getBoolean("middleware.quiet")) {
                    System.out.printf("[Broker] client connected: %s%n", clientSocket.getRemoteSocketAddress());
                }
                clientExecutor.execute(new ClientHandler(clientSocket, messageQueue, subscriptionManager));
            } catch (IOException e) {
                if (running) {
                    throw e;
                }
            }
        }
    }

    public void stop() {
        running = false;
        dispatcher.stop();
        clientExecutor.shutdownNow();
        if (dispatcherThread != null) {
            dispatcherThread.interrupt();
        }
        try {
            if (serverSocket != null) {
                serverSocket.close();
            }
        } catch (IOException ignored) {
        }
    }

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;
        new BrokerServer(port).start();
    }
}

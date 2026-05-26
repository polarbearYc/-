package middleware.client;

import middleware.common.Message;

public interface EventListener {
    void onEvent(Message message);
}

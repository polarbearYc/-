package middleware.common;

public class Message {
    private String type;
    private String topic;
    private String payload;
    private long timestamp;

    public Message() {
    }

    public Message(MessageType type, String topic, String payload) {
        this(type.name(), topic, payload, System.currentTimeMillis());
    }

    public Message(String type, String topic, String payload, long timestamp) {
        this.type = type;
        this.topic = topic;
        this.payload = payload;
        this.timestamp = timestamp;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public MessageType getMessageType() {
        return MessageType.valueOf(type);
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getPayload() {
        return payload;
    }

    public void setPayload(String payload) {
        this.payload = payload;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return "Message{" +
                "type='" + type + '\'' +
                ", topic='" + topic + '\'' +
                ", payload='" + payload + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}

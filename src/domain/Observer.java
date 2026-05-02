package domain;

public interface Observer {
    void update(String topic, String message);
}

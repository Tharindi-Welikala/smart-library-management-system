package notify;

import domain.Observer;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class NotificationService {

    private final Map<String, List<Observer>> subs = new ConcurrentHashMap<>();
    private final List<String> log = Collections.synchronizedList(new ArrayList<>());

    public void register(String topic, Observer o) {
        List<Observer> list = subs.computeIfAbsent(topic, k -> new ArrayList<>());
        if (!list.contains(o)) {
            list.add(o);
        }
    }

    public void unregister(String topic, Observer o) {
        List<Observer> list = subs.get(topic);
        if (list != null) list.remove(o);
    }

    public void notify(String topic, String message) {
        log.add("[" + topic + "] " + message);

        List<Observer> list = subs.get(topic);
        if (list != null) {
            for (Observer o : new ArrayList<>(list)) {
                o.update(topic, message);
            }
        }
    }

    public void printLog() {
        synchronized (log) {
            for (String s : log) System.out.println(s);
        }
    }

    public static void logStatic(String msg) {
        System.out.println("[NOTIFY] " + msg);
    }
}

package repository;

import domain.User;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class UserRepository {

    private final Map<String, User> users = new ConcurrentHashMap<>();

    public void save(User u) {
        users.put(u.getUserId(), u);
    }

    public User get(String id) {
        return users.get(id);
    }

    public List<User> getAll() {
        return new ArrayList<>(users.values());
    }

    public void add(User u) {
        users.put(u.getUserId(), u);
    }

    public void remove(String id) {
        users.remove(id);
    }
}

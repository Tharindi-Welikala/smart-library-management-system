package repository;

import domain.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class BookRepository {

    private final Map<String, Book> map = new ConcurrentHashMap<>();
    private final Map<String, Book> baseStore = new ConcurrentHashMap<>();

    public void save(Book b) {
        map.put(b.getBookId(), b);
        baseStore.put(b.getBookId(), unwrap(b));
    }

    public Book get(String id) {
        return map.get(id);
    }

    public List<Book> getAll() {
        return new ArrayList<>(map.values());
    }

    /**
     * Applies or clears a {@link BookDecorator}. {@code kind}: none, featured, recommended, special.
     */
    public void setDecoration(String id, String kind) {
        Book current = map.get(id);
        if (current == null) return;

        Book base = unwrap(current);
        baseStore.put(id, base);

        String k = kind == null ? "none" : kind.trim().toLowerCase();
        Book decorated = switch (k) {
            case "none", "clear", "" -> base;
            case "featured" -> new FeaturedBook(base);
            case "recommended" -> new RecommendedBook(base);
            case "special", "specialedition", "special_edition" -> new SpecialEditionBook(base);
            default -> current;
        };
        map.put(id, decorated);
    }

    private Book unwrap(Book b) {
        if (b instanceof BookDecorator) return ((BookDecorator) b).decorated;
        return b;
    }

    public void add(Book b) {
        map.put(b.getBookId(), b);
        baseStore.put(b.getBookId(), unwrap(b));
    }

    public void remove(String id) {
        map.remove(id);
        baseStore.remove(id);
    }
}

package domain;

public class RecommendedBook extends BookDecorator {
    public RecommendedBook(Book b) {
        super(b);
    }

    @Override
    public String basicString() {
        return "[RECOMMENDED] " + decorated.basicString();
    }
}

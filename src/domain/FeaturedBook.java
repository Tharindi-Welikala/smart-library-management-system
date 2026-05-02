package domain;

public class FeaturedBook extends BookDecorator {
    public FeaturedBook(Book b) {
        super(b);
    }

    @Override
    public String basicString() {
        return "[FEATURED] " + decorated.basicString();
    }
}

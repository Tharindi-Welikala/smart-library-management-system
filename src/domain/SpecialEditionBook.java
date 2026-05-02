package domain;

public class SpecialEditionBook extends BookDecorator {
    public SpecialEditionBook(Book b) {
        super(b);
    }

    @Override
    public String basicString() {
        return "[SPECIAL EDITION] " + decorated.basicString();
    }
}

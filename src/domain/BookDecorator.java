package domain;

public abstract class BookDecorator extends Book {
    public final Book decorated;

    protected BookDecorator(Book decorated) {
        super(new Book.Builder(
                decorated.getBookId(),
                decorated.getTitle(),
                decorated.getAuthor()
        ).category(decorated.getCategory()).isbn(decorated.getIsbn())
                .reviews(decorated.getReviews()).tags(decorated.getTags()).edition(decorated.getEdition()));

        this.decorated = decorated;
    }

    @Override public String getReviews() { return decorated.getReviews(); }
    @Override public String getTags() { return decorated.getTags(); }
    @Override public String getEdition() { return decorated.getEdition(); }

    @Override public String basicString() { return decorated.basicString(); }
    @Override public BookState getState() { return decorated.getState(); }
    @Override public void setState(BookState s) { decorated.setState(s); }

    @Override public void enqueueReservation(String u) { decorated.enqueueReservation(u); }
    @Override public String nextReservation() { return decorated.nextReservation(); }
    @Override public boolean hasReservations() { return decorated.hasReservations(); }
    @Override public java.util.List<String> currentReservations() { return decorated.currentReservations(); }
    @Override public boolean removeReservation(String u) { return decorated.removeReservation(u); }

    @Override public void addBorrowRecord(BorrowRecord r) { decorated.addBorrowRecord(r); }
    @Override public boolean removeBorrowRecord(BorrowRecord r) { return decorated.removeBorrowRecord(r); }
    @Override public void replaceBorrowHistory(java.util.List<BorrowRecord> history, int borrowedCount) {
        decorated.replaceBorrowHistory(history, borrowedCount);
    }
    @Override public java.util.List<BorrowRecord> getBorrowHistory() { return decorated.getBorrowHistory(); }
    @Override public int getTimesBorrowed() { return decorated.getTimesBorrowed(); }
}

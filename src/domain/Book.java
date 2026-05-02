package domain;

import java.util.*;

public class Book {
    private final String bookId;
    private final String title;
    private final String author;
    private final String category;
    private final String isbn;
    private final String reviews;
    private final String tags;
    private final String edition;

    private BookState state;
    private final List<BorrowRecord> borrowHistory = new ArrayList<>();
    private final Deque<String> reservationQueue = new ArrayDeque<>();
    private int timesBorrowed = 0;

    protected Book(Builder b) {
        this.bookId = b.bookId;
        this.title = b.title;
        this.author = b.author;
        this.category = b.category;
        this.isbn = b.isbn;
        this.reviews = b.reviews;
        this.tags = b.tags;
        this.edition = b.edition;
        this.state = new AvailableState();
    }

    public static class Builder {
        private final String bookId;
        private final String title;
        private final String author;
        private String category = "";
        private String isbn = "";
        private String reviews = "";
        private String tags = "";
        private String edition = "";

        public Builder(String id, String title, String author) {
            this.bookId = id;
            this.title = title;
            this.author = author;
        }

        public Builder category(String c) { this.category = c; return this; }
        public Builder isbn(String i) { this.isbn = i; return this; }
        public Builder reviews(String r) { this.reviews = r; return this; }
        public Builder tags(String t) { this.tags = t; return this; }
        public Builder edition(String e) { this.edition = e; return this; }

        public Book build() { return new Book(this); }
    }

    // Getters
    public String getBookId() { return bookId; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCategory() { return category; }
    public String getIsbn() { return isbn; }
    public String getReviews() { return reviews; }
    public String getTags() { return tags; }
    public String getEdition() { return edition; }

    // State
    public BookState getState() { return state; }
    public void setState(BookState s) { this.state = s; }

    // Reservation queue
    public void enqueueReservation(String uid) { reservationQueue.addLast(uid); }
    public String nextReservation() { return reservationQueue.pollFirst(); }
    public boolean hasReservations() { return !reservationQueue.isEmpty(); }
    public List<String> currentReservations() { return new ArrayList<>(reservationQueue); }
    public boolean removeReservation(String uid) { return reservationQueue.remove(uid); }

    // Borrowing
    public void addBorrowRecord(BorrowRecord r) {
        borrowHistory.add(r);
        timesBorrowed++;
    }

    /** Removes a borrow record and decrements the borrow counter (e.g. undo borrow). */
    public boolean removeBorrowRecord(BorrowRecord r) {
        if (borrowHistory.remove(r)) {
            timesBorrowed = Math.max(0, timesBorrowed - 1);
            return true;
        }
        return false;
    }

    /** Replaces history and counter without re-incrementing per record (e.g. librarian update). */
    public void replaceBorrowHistory(List<BorrowRecord> history, int borrowedCount) {
        borrowHistory.clear();
        borrowHistory.addAll(history);
        this.timesBorrowed = borrowedCount;
    }

    public List<BorrowRecord> getBorrowHistory() { return Collections.unmodifiableList(borrowHistory); }
    public int getTimesBorrowed() { return timesBorrowed; }

    public String basicString() {
        return String.format("[%s] %s by %s | State=%s | Reservations=%d | BorrowedTimes=%d",
                bookId, title, author, state.getName(), reservationQueue.size(), timesBorrowed);
    }
}

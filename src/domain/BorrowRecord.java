package domain;

import java.time.LocalDate;

public class BorrowRecord {
    public final String bookId, userId;
    public final LocalDate borrowDate;
    public final LocalDate dueDate;

    public LocalDate returnDate = null;
    public double fine = 0;

    public BorrowRecord(String bookId, String userId, LocalDate b, LocalDate d) {
        this.bookId = bookId;
        this.userId = userId;
        this.borrowDate = b;
        this.dueDate = d;
    }

    public void setReturn(LocalDate date) {
        this.returnDate = date;
    }

    @Override
    public String toString() {
        return "BorrowRecord(book=" + bookId + ", user=" + userId +
                ", borrow=" + borrowDate + ", due=" + dueDate +
                ", return=" + returnDate + ", fine=" + fine + ")";
    }
}

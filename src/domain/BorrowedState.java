package domain;

import java.time.LocalDate;
import service.LibraryService;

public class BorrowedState implements BookState {
    private final String borrowerId;
    private final LocalDate dueDate;

    public BorrowedState(String uid, LocalDate due) {
        this.borrowerId = uid;
        this.dueDate = due;
    }

    @Override
    public boolean borrow(Book book, String userId, LibraryService lib) {
        return false;
    }

    @Override
    public boolean returnBook(Book book, String userId, LibraryService lib) {

        book.setState(new AvailableState());

        if (book.hasReservations()) {
            String next = book.nextReservation();
            if (next != null) {
                book.setState(new ReservedState(
                        next,
                        LocalDate.now().plusDays(lib.getHoldDays())
                ));
                lib.notificationService.notify(
                        "bookAvailable:" + book.getBookId(),
                        "Book '" + book.getTitle() + "' is available for pickup by " + next
                );
            }
        }
        return true;
    }

    @Override
    public boolean reserve(Book book, String userId, LibraryService lib) {
        book.enqueueReservation(userId);
        return true;
    }

    @Override
    public String getName() {
        return "Borrowed(by=" + borrowerId + ",due=" + dueDate + ")";
    }

    public LocalDate getDueDate() { return dueDate; }
    public String getBorrowerId() { return borrowerId; }
}

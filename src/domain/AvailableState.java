package domain;

import java.time.LocalDate;
import service.LibraryService;

public class AvailableState implements BookState {

    @Override
    public boolean borrow(Book book, String userId, LibraryService lib) {
        book.setState(new BorrowedState(
                userId,
                LocalDate.now().plusDays(lib.getLoanDaysFor(userId))
        ));
        return true;
    }

    @Override
    public boolean returnBook(Book book, String userId, LibraryService lib) {
        return false;
    }

    @Override
    public boolean reserve(Book book, String userId, LibraryService lib) {
        return false;
    }

    @Override
    public String getName() { return "Available"; }
}

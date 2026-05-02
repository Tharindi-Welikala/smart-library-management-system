package domain;

import java.time.LocalDate;
import service.LibraryService;

public class ReservedState implements BookState {
    private final String reserverId;
    private final LocalDate holdUntil;

    public ReservedState(String reserverId, LocalDate holdUntil) {
        this.reserverId = reserverId;
        this.holdUntil = holdUntil;
    }

    @Override
    public boolean borrow(Book book, String userId, LibraryService lib) {
        if (!userId.equals(reserverId)) return false;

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
        book.enqueueReservation(userId);
        return true;
    }

    @Override
    public String getName() {
        return "Reserved(by="+reserverId+",holdUntil="+holdUntil+")";
    }

    public String getReserverId() { return reserverId; }
}

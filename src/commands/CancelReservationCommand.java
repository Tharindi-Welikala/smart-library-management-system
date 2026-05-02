package commands;

import domain.*;
import service.LibraryService;

import java.time.LocalDate;
import java.util.List;

public class CancelReservationCommand implements Command {

    private final LibraryService lib;
    private final String bookId, userId;
    private boolean cancelled = false;

    public CancelReservationCommand(LibraryService lib, String bookId, String userId) {
        this.lib = lib;
        this.bookId = bookId;
        this.userId = userId;
    }

    @Override
    public void execute() {
        Book b = lib.bookRepo.get(bookId);
        User u = lib.userRepo.get(userId);

        if (b == null || u == null) {
            System.out.println("Invalid book or user.");
            return;
        }

        List<String> reservations = b.currentReservations();
        if (!reservations.contains(userId)) {
            System.out.println("No reservation found for user " + userId + " on book " + bookId + ".");
            return;
        }

        b.removeReservation(userId);
        cancelled = true;

        // If the book was in ReservedState for this user, revert to Available
        BookState state = b.getState();
        if (state instanceof ReservedState rs && rs.getReserverId().equals(userId)) {
            if (b.hasReservations()) {
                String next = b.nextReservation();
                b.setState(new ReservedState(next, LocalDate.now().plusDays(lib.getHoldDays())));
                lib.notificationService.notify(
                        "bookAvailable:" + bookId,
                        "Book '" + b.getTitle() + "' is now available for pickup by " + next
                );
            } else {
                b.setState(new AvailableState());
            }
        }

        lib.notificationService.unregister("bookAvailable:" + bookId, u);

        lib.notificationService.notify("cancelReservation",
                "User " + userId + " cancelled reservation on book " + bookId);

        lib.commandHistory.push(this);
        System.out.println("Reservation cancelled.");
    }

    @Override
    public void undo() {
        if (!cancelled) {
            System.out.println("Nothing to undo.");
            return;
        }

        Book b = lib.bookRepo.get(bookId);
        User u = lib.userRepo.get(userId);
        if (b == null) {
            System.out.println("Book not found.");
            return;
        }

        b.enqueueReservation(userId);

        // If book became Available after cancel, put it back to Reserved for this user
        if (b.getState() instanceof AvailableState) {
            b.setState(new ReservedState(userId, LocalDate.now().plusDays(lib.getHoldDays())));
        }

        if (u != null) {
            lib.notificationService.register("bookAvailable:" + bookId, u);
        }

        System.out.println("Undo cancel: reservation restored for user " + userId + " on book " + bookId + ".");
    }

    @Override
    public String getDesc() {
        return "CancelReservation " + bookId + " by " + userId;
    }
}

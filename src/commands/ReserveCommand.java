package commands;

import domain.*;
import service.LibraryService;

import java.time.LocalDate;

public class ReserveCommand implements Command {

    private final LibraryService lib;
    private final String bookId, userId;
    private boolean reserveSucceeded = false;

    public ReserveCommand(LibraryService lib, String bookId, String userId) {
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

        boolean ok = b.getState().reserve(b, userId, lib);

        if (ok) {
            reserveSucceeded = true;
            lib.notificationService.register("bookAvailable:" + bookId, u);

            lib.notificationService.notify("reserve",
                    "User " + userId + " reserved book " + bookId);

            lib.commandHistory.push(this);

            System.out.println("Reservation placed.");
        } else {
            if (b.getState() instanceof AvailableState) {
                System.out.println("Book " + bookId + " is currently available — borrow it directly instead of reserving.");
            } else {
                System.out.println("Could not reserve.");
            }
        }
    }

    @Override
    public void undo() {
        if (!reserveSucceeded) {
            System.out.println("Nothing to undo.");
            return;
        }

        Book b = lib.bookRepo.get(bookId);
        User u = lib.userRepo.get(userId);
        if (b == null) {
            System.out.println("Book not found.");
            return;
        }

        b.removeReservation(userId);

        BookState state = b.getState();
        if (state instanceof ReservedState rs && rs.getReserverId().equals(userId)) {
            if (b.hasReservations()) {
                String next = b.nextReservation();
                b.setState(new ReservedState(next, LocalDate.now().plusDays(lib.getHoldDays())));
            } else {
                b.setState(new AvailableState());
            }
        }

        if (u != null) {
            lib.notificationService.unregister("bookAvailable:" + bookId, u);
        }

        reserveSucceeded = false;
        System.out.println("Undo reserve: reservation removed for user " + userId + " on book " + bookId + ".");
    }

    @Override
    public String getDesc() {
        return "Reserve " + bookId + " by " + userId;
    }
}

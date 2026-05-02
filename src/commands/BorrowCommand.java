package commands;

import domain.*;
import service.LibraryService;

import java.time.LocalDate;

public class BorrowCommand implements Command {

    private final LibraryService lib;
    private final String bookId, userId;
    private BorrowRecord createdRecord = null;
    private BookState stateBeforeBorrow = null;

    public BorrowCommand(LibraryService lib, String bookId, String userId) {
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

        if (lib.userHasReachedLimit(userId)) {
            System.out.println("User has reached borrow limit.");
            return;
        }

        if (lib.userHasOverdue(userId)) {
            System.out.println("User has overdue books.");
            return;
        }

        BookState prior = b.getState();
        boolean ok = prior.borrow(b, userId, lib);

        if (ok) {
            LocalDate borrowDate = LocalDate.now();
            LocalDate due = borrowDate.plusDays(lib.getLoanDaysFor(userId));

            createdRecord = new BorrowRecord(bookId, userId, borrowDate, due);
            stateBeforeBorrow = prior;

            b.addBorrowRecord(createdRecord);
            u.addBorrowRecord(createdRecord);
            lib.borrowRecords.add(createdRecord);

            if (prior instanceof ReservedState rs && rs.getReserverId().equals(userId)) {
                lib.notificationService.unregister("bookAvailable:" + bookId, u);
            }

            lib.notificationService.notify("borrow",
                    "User " + userId + " borrowed book " + bookId + " due " + due);

            lib.commandHistory.push(this);

            System.out.println("Borrow successful. Due: " + due);
        } else {
            System.out.println("Cannot borrow (state prevents it).");
        }
    }

    @Override
    public void undo() {
        if (createdRecord == null || stateBeforeBorrow == null) {
            System.out.println("Nothing to undo.");
            return;
        }

        Book b = lib.bookRepo.get(bookId);
        User u = lib.userRepo.get(userId);
        if (b == null) {
            System.out.println("Book not found.");
            return;
        }

        lib.borrowRecords.remove(createdRecord);
        b.removeBorrowRecord(createdRecord);
        if (u != null) {
            u.removeBorrowRecord(createdRecord);
        }

        b.setState(stateBeforeBorrow);
        if (stateBeforeBorrow instanceof ReservedState rs && rs.getReserverId().equals(userId) && u != null) {
            lib.notificationService.register("bookAvailable:" + bookId, u);
        }

        createdRecord = null;
        stateBeforeBorrow = null;

        System.out.println("Undo borrow: borrow of book " + bookId + " was reversed.");
    }

    @Override
    public String getDesc() {
        return "Borrow " + bookId + " by " + userId;
    }
}

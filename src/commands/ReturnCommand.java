package commands;

import domain.*;
import service.LibraryService;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.Optional;

public class ReturnCommand implements Command {

    private final LibraryService lib;
    private final String bookId, userId;

    private BorrowRecord returnedRecord = null;
    private double fineCharged = 0;

    public ReturnCommand(LibraryService lib, String bookId, String userId) {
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

        Optional<BorrowRecord> match =
                lib.borrowRecords.stream()
                        .filter(r -> r.bookId.equals(bookId) && r.userId.equals(userId) && r.returnDate == null)
                        .max(Comparator.comparing(r -> r.borrowDate));

        if (!match.isPresent()) {
            System.out.println("No active borrow record found.");
            return;
        }

        returnedRecord = match.get();
        returnedRecord.setReturn(LocalDate.now());

        long daysLate = ChronoUnit.DAYS.between(returnedRecord.dueDate, returnedRecord.returnDate);

        if (daysLate > 0) {
            var calc = lib.getFineCalculatorFor(u.getMembershipType());
            fineCharged = calc.calculateFine(daysLate);
            returnedRecord.fine = fineCharged;

            lib.notificationService.notify("fine",
                    "User " + userId + " charged LKR " + fineCharged + " for " + daysLate + " days late");
        }

        b.getState().returnBook(b, userId, lib);

        lib.commandHistory.push(this);

        System.out.println("Return processed. Fine: LKR " + fineCharged);
    }

    @Override
    public void undo() {
        if (returnedRecord == null) {
            System.out.println("Nothing to undo.");
            return;
        }

        returnedRecord.returnDate = null;
        returnedRecord.fine = 0;

        Book b = lib.bookRepo.get(bookId);

        b.setState(new BorrowedState(userId, returnedRecord.dueDate));

        System.out.println("Undo return: Book set back to borrowed.");
    }

    @Override
    public String getDesc() {
        return "Return " + bookId + " by " + userId;
    }
}

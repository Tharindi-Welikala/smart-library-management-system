package service;

import commands.Command;
import commands.CommandHistory;
import domain.*;
import notify.NotificationService;
import notify.NotificationScheduler;
import repository.BookRepository;
import repository.UserRepository;
import strategy.*;

import java.time.LocalDate;
import java.util.*;

public class LibraryService {

    public final BookRepository bookRepo = new BookRepository();
    public final UserRepository userRepo = new UserRepository();

    public final List<BorrowRecord> borrowRecords =
            Collections.synchronizedList(new ArrayList<>());

    public final NotificationService notificationService = new NotificationService();
    public final CommandHistory commandHistory = new CommandHistory();
    public final ReportService reportService = new ReportService(this);
    public final NotificationScheduler notificationScheduler = new NotificationScheduler(this);

    private final Map<MembershipType,Integer> borrowLimits = Map.of(
            MembershipType.STUDENT, 5,
            MembershipType.FACULTY, 10,
            MembershipType.GUEST, 2
    );

    private final Map<MembershipType,Integer> loanDays = Map.of(
            MembershipType.STUDENT, 14,
            MembershipType.FACULTY, 30,
            MembershipType.GUEST, 7
    );

    private final int holdDays = 2;

    public void seedSampleData() {
        Book b1 = new Book.Builder("B001","Design Patterns","Harry Styles")
                .category("CS").isbn("978-0201633610")
                .reviews("Seminal patterns reference")
                .tags("GoF,design-patterns")
                .edition("1st")
                .build();

        Book b2 = new Book.Builder("B002","Clean Code","Robert Martin")
                .category("CS").isbn("978-0132350884").build();

        Book b3 = new Book.Builder("B003","Introduction to Algorithms","Bob Martin")
                .category("CS").isbn("978-0262033848").build();

        bookRepo.save(b1);
        bookRepo.save(b2);
        bookRepo.save(b3);

        User u1 = new User("U100","Luke","lukeh@gmail.com","0770000001", MembershipType.STUDENT);
        User u2 = new User("U101","Ashton","ashton@gmail.com","0770000002", MembershipType.FACULTY);
        User u3 = new User("U102","Calum","calum@gmail.com","0770000003", MembershipType.GUEST);

        userRepo.save(u1);
        userRepo.save(u2);
        userRepo.save(u3);

        // Users register for per-book availability when they place a reservation.
        // Global due-soon / overdue topics:
        for (User u : userRepo.getAll()) {
            notificationService.register("dueSoon", u);
            notificationService.register("overdue", u);
        }
    }

    public void executeCommand(Command c) {
        c.execute();
    }

    public void undoLastCommand() {
        Command c = commandHistory.pop();
        if (c == null) {
            System.out.println("No commands to undo.");
            return;
        }
        c.undo();
    }

    // --- Book management ---

    public boolean updateBook(String bookId, String newTitle, String newAuthor, String newCategory, String newIsbn,
                              String newReviews, String newTags, String newEdition) {
        Book existing = bookRepo.get(bookId);
        if (existing == null) return false;
        Book updated = new Book.Builder(bookId,
                newTitle.isEmpty() ? existing.getTitle() : newTitle,
                newAuthor.isEmpty() ? existing.getAuthor() : newAuthor)
                .category(newCategory.isEmpty() ? existing.getCategory() : newCategory)
                .isbn(newIsbn.isEmpty() ? existing.getIsbn() : newIsbn)
                .reviews(newReviews.isEmpty() ? existing.getReviews() : newReviews)
                .tags(newTags.isEmpty() ? existing.getTags() : newTags)
                .edition(newEdition.isEmpty() ? existing.getEdition() : newEdition)
                .build();
        updated.setState(existing.getState());
        updated.replaceBorrowHistory(new ArrayList<>(existing.getBorrowHistory()), existing.getTimesBorrowed());
        // Preserve any pending reservations
        for (String uid : existing.currentReservations()) {
            updated.enqueueReservation(uid);
        }
        bookRepo.save(updated);
        return true;
    }

    public boolean removeBook(String bookId) {
        Book b = bookRepo.get(bookId);
        if (b == null) return false;
        BookState state = b.getState();
        if (state instanceof BorrowedState || state instanceof ReservedState) {
            System.out.println("Cannot remove: book is currently borrowed or reserved.");
            return false;
        }
        bookRepo.remove(bookId);
        return true;
    }

    // --- User management ---

    public boolean updateUser(String userId, String newName, String newEmail, String newContact) {
        User existing = userRepo.get(userId);
        if (existing == null) return false;
        User updated = new User.UserBuilder()
                .setId(userId)
                .setName(newName.isEmpty() ? existing.getName() : newName)
                .setEmail(newEmail.isEmpty() ? existing.getEmail() : newEmail)
                .setContact(newContact.isEmpty() ? existing.getContact() : newContact)
                .setMembershipType(existing.getMembershipType())
                .build();
        for (BorrowRecord r : existing.getBorrowed()) updated.addBorrowRecord(r);

        // Transfer Observer registrations from old to new User object
        notificationService.unregister("dueSoon", existing);
        notificationService.unregister("overdue", existing);
        notificationService.register("dueSoon", updated);
        notificationService.register("overdue", updated);

        userRepo.save(updated);
        return true;
    }

    public boolean removeUser(String userId) {
        User u = userRepo.get(userId);
        if (u == null) return false;
        boolean hasActive = borrowRecords.stream()
                .anyMatch(r -> r.userId.equals(userId) && r.returnDate == null);
        if (hasActive) {
            System.out.println("Cannot remove: user has active borrows.");
            return false;
        }
        userRepo.remove(userId);
        return true;
    }

    public int getLoanDaysFor(String userId) {
        User u = userRepo.get(userId);
        if (u == null) return 14;
        return loanDays.getOrDefault(u.getMembershipType(), 14);
    }

    public int getHoldDays() { return holdDays; }

    public FineCalculator getFineCalculatorFor(MembershipType m) {
        return switch (m) {
            case STUDENT -> new StudentFine();
            case FACULTY -> new FacultyFine();
            default -> new GuestFine();
        };
    }

    public boolean userHasReachedLimit(String userId) {
        User u = userRepo.get(userId);
        if (u == null) return true;

        long active = borrowRecords.stream()
                .filter(r -> r.userId.equals(userId) && r.returnDate == null)
                .count();

        int limit = borrowLimits.getOrDefault(u.getMembershipType(), 5);
        return active >= limit;
    }

    public boolean userHasOverdue(String userId) {
        LocalDate today = LocalDate.now();

        return borrowRecords.stream()
                .anyMatch(r -> r.userId.equals(userId)
                        && r.returnDate == null
                        && r.dueDate.isBefore(today));
    }
}

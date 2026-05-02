package cli;

import commands.*;
import domain.*;
import service.LibraryService;

import java.util.Scanner;

public class CLI {

    private final Scanner scanner = new Scanner(System.in);
    private final LibraryService lib;

    public CLI(LibraryService lib) {
        this.lib = lib;
    }

    public void run() {
        lib.seedSampleData();
        System.out.println("Smart Library Management System");

        boolean running = true;

        while (running) {
            showMenu();
            System.out.print("Choice: ");

            String ch = scanner.nextLine().trim();

            switch (ch) {
                case "1"  -> listBooks();
                case "2"  -> listUsers();
                case "3"  -> borrowBook();
                case "4"  -> returnBook();
                case "5"  -> reserveBook();
                case "6"  -> cancelReservation();
                case "7"  -> lib.undoLastCommand();
                case "8"  -> showReports();
                case "9"  -> toggleFeature();
                case "10" -> lib.notificationService.printLog();
                case "11" -> lib.notificationScheduler.checkAndNotify();
                case "12" -> addBook();
                case "13" -> updateBook();
                case "14" -> removeBook();
                case "15" -> addUser();
                case "16" -> updateUser();
                case "17" -> removeUser();
                case "0"  -> running = false;
                default   -> System.out.println("Invalid choice");
            }
        }

        System.out.println("Exiting. Goodbye!");
    }

    private void showMenu() {
        System.out.println("\nMenu:");
        System.out.println("--- Browsing ---");
        System.out.println("1.  List Books");
        System.out.println("2.  List Users");
        System.out.println("--- Borrowing ---");
        System.out.println("3.  Borrow Book");
        System.out.println("4.  Return Book");
        System.out.println("5.  Reserve Book");
        System.out.println("6.  Cancel Reservation");
        System.out.println("7.  Undo Last Action");
        System.out.println("--- Reports & Notifications ---");
        System.out.println("8.  Reports");
        System.out.println("9.  Set Book Decoration (Featured / Recommended / Special / None)");
        System.out.println("10. Show Notification Log");
        System.out.println("11. Run Due-Date & Overdue Notification Check");
        System.out.println("--- Book Management ---");
        System.out.println("12. Add New Book");
        System.out.println("13. Update Book");
        System.out.println("14. Remove Book");
        System.out.println("--- User Management ---");
        System.out.println("15. Add New User");
        System.out.println("16. Update User");
        System.out.println("17. Remove User");
        System.out.println("0.  Exit");
    }

    // ---- Browsing ----

    private void listBooks() {
        var books = lib.bookRepo.getAll();
        if (books.isEmpty()) { System.out.println("No books in system."); return; }
        for (Book b : books) System.out.println(b.basicString());
    }

    private void listUsers() {
        var users = lib.userRepo.getAll();
        if (users.isEmpty()) { System.out.println("No users in system."); return; }
        for (User u : users) System.out.println(u);
    }

    // ---- Borrowing ----

    private void borrowBook() {
        System.out.print("User ID: ");
        String uid = scanner.nextLine().trim();
        System.out.print("Book ID: ");
        String bid = scanner.nextLine().trim();
        lib.executeCommand(new BorrowCommand(lib, bid, uid));
    }

    private void returnBook() {
        System.out.print("User ID: ");
        String uid = scanner.nextLine().trim();
        System.out.print("Book ID: ");
        String bid = scanner.nextLine().trim();
        lib.executeCommand(new ReturnCommand(lib, bid, uid));
    }

    private void reserveBook() {
        System.out.print("User ID: ");
        String uid = scanner.nextLine().trim();
        System.out.print("Book ID: ");
        String bid = scanner.nextLine().trim();
        lib.executeCommand(new ReserveCommand(lib, bid, uid));
    }

    private void cancelReservation() {
        System.out.print("User ID: ");
        String uid = scanner.nextLine().trim();
        System.out.print("Book ID: ");
        String bid = scanner.nextLine().trim();
        lib.executeCommand(new CancelReservationCommand(lib, bid, uid));
    }

    // ---- Reports ----

    private void showReports() {
        System.out.println("\nReports:");
        System.out.println("1. Most Borrowed Books");
        System.out.println("2. Active Borrowers");
        System.out.println("3. Overdue Books");
        System.out.print("Choice: ");
        String c = scanner.nextLine().trim();
        switch (c) {
            case "1" -> lib.reportService.reportMostBorrowed().forEach(System.out::println);
            case "2" -> lib.reportService.reportActiveBorrowers().forEach(System.out::println);
            case "3" -> lib.reportService.reportOverdueBooks().forEach(System.out::println);
            default  -> System.out.println("Invalid");
        }
    }

    private void toggleFeature() {
        System.out.print("Book ID: ");
        String id = scanner.nextLine().trim();
        Book b = lib.bookRepo.get(id);
        if (b == null) { System.out.println("No such book"); return; }

        System.out.println("Decoration: 1=Featured  2=Recommended  3=Special edition  4=None (clear)");
        System.out.print("Choice: ");
        String d = scanner.nextLine().trim();
        String kind = switch (d) {
            case "1" -> "featured";
            case "2" -> "recommended";
            case "3" -> "special";
            case "4" -> "none";
            default -> {
                System.out.println("Invalid choice.");
                yield "";
            }
        };
        if (kind.isEmpty()) return;

        lib.bookRepo.setDecoration(id, kind);
        System.out.println("Decoration updated for book " + id + ".");
    }

    // ---- Book management ----

    private void addBook() {
        System.out.print("Book ID: ");
        String id = scanner.nextLine().trim();
        System.out.print("Title: ");
        String title = scanner.nextLine().trim();
        System.out.print("Author: ");
        String author = scanner.nextLine().trim();
        System.out.print("Category (optional): ");
        String category = scanner.nextLine().trim();
        System.out.print("ISBN (optional): ");
        String isbn = scanner.nextLine().trim();
        System.out.print("Reviews (optional): ");
        String reviews = scanner.nextLine().trim();
        System.out.print("Tags (optional, comma-separated): ");
        String tags = scanner.nextLine().trim();
        System.out.print("Edition (optional): ");
        String edition = scanner.nextLine().trim();

        Book.Builder builder = new Book.Builder(id, title, author);
        if (!category.isEmpty()) builder.category(category);
        if (!isbn.isEmpty()) builder.isbn(isbn);
        if (!reviews.isEmpty()) builder.reviews(reviews);
        if (!tags.isEmpty()) builder.tags(tags);
        if (!edition.isEmpty()) builder.edition(edition);
        Book book = builder.build();
        lib.bookRepo.add(book);
        System.out.println("Book added: " + book.basicString());
    }

    private void updateBook() {
        System.out.print("Book ID to update: ");
        String id = scanner.nextLine().trim();
        Book existing = lib.bookRepo.get(id);
        if (existing == null) { System.out.println("Book not found."); return; }

        System.out.println("Leave field blank to keep current value.");
        System.out.print("New Title [" + existing.getTitle() + "]: ");
        String title = scanner.nextLine().trim();
        System.out.print("New Author [" + existing.getAuthor() + "]: ");
        String author = scanner.nextLine().trim();
        System.out.print("New Category [" + existing.getCategory() + "]: ");
        String category = scanner.nextLine().trim();
        System.out.print("New ISBN [" + existing.getIsbn() + "]: ");
        String isbn = scanner.nextLine().trim();
        System.out.print("New Reviews [" + existing.getReviews() + "]: ");
        String reviews = scanner.nextLine().trim();
        System.out.print("New Tags [" + existing.getTags() + "]: ");
        String tags = scanner.nextLine().trim();
        System.out.print("New Edition [" + existing.getEdition() + "]: ");
        String edition = scanner.nextLine().trim();

        if (lib.updateBook(id, title, author, category, isbn, reviews, tags, edition)) {
            System.out.println("Book updated: " + lib.bookRepo.get(id).basicString());
        } else {
            System.out.println("Update failed.");
        }
    }

    private void removeBook() {
        System.out.print("Book ID to remove: ");
        String id = scanner.nextLine().trim();
        if (lib.removeBook(id)) {
            System.out.println("Book " + id + " removed.");
        } else {
            System.out.println("Could not remove book (not found or currently borrowed/reserved).");
        }
    }

    // ---- User management ----

    private void addUser() {
        System.out.print("User ID: ");
        String id = scanner.nextLine().trim();
        System.out.print("Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Membership Type (STUDENT/FACULTY/GUEST): ");
        String m = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Contact: ");
        String contact = scanner.nextLine().trim();

        MembershipType type;
        try {
            type = MembershipType.valueOf(m.toUpperCase());
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid membership type. Defaulting to STUDENT.");
            type = MembershipType.STUDENT;
        }

        User user = new User.UserBuilder()
                .setId(id).setName(name).setEmail(email)
                .setContact(contact).setMembershipType(type)
                .build();

        lib.userRepo.add(user);

        // Register the new user as an Observer for notifications
        lib.notificationService.register("dueSoon", user);
        lib.notificationService.register("overdue", user);

        System.out.println("User added: " + user);
    }

    private void updateUser() {
        System.out.print("User ID to update: ");
        String id = scanner.nextLine().trim();
        User existing = lib.userRepo.get(id);
        if (existing == null) { System.out.println("User not found."); return; }

        System.out.println("Leave field blank to keep current value.");
        System.out.print("New Name [" + existing.getName() + "]: ");
        String name = scanner.nextLine().trim();
        System.out.print("New Email [" + existing.getEmail() + "]: ");
        String email = scanner.nextLine().trim();
        System.out.print("New Contact [" + existing.getContact() + "]: ");
        String contact = scanner.nextLine().trim();

        if (lib.updateUser(id, name, email, contact)) {
            System.out.println("User updated: " + lib.userRepo.get(id));
        } else {
            System.out.println("Update failed.");
        }
    }

    private void removeUser() {
        System.out.print("User ID to remove: ");
        String id = scanner.nextLine().trim();
        if (lib.removeUser(id)) {
            System.out.println("User " + id + " removed.");
        } else {
            System.out.println("Could not remove user (not found or has active borrows).");
        }
    }
}

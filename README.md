# Smart Library Management System (SLMS)

A command-line Java application for managing a university library. Supports book borrowing, returning, reservations, fine calculation, and proactive notifications for overdue and due-soon books.

Built for CI6115 Programming III — Patterns and Algorithms (Kingston University / ESOFT).

---

## Requirements

- Java 17 or later

---

## Compiling

From the project root directory:

```bash
mkdir -p bin
find src -name "*.java" | xargs javac -d bin -sourcepath src
```

---

## Running

```bash
cd bin
java SLMSApp
```

---

## Menu Options

| Option | Description |
|--------|-------------|
| **Browsing** | |
| 1 | List all books (ID, title, author, state, reservations, borrow count) |
| 2 | List all users (ID, name, membership type, borrow count) |
| **Borrowing** | |
| 3 | Borrow a book (checks availability, borrow limit, and overdue status) |
| 4 | Return a book (calculates and displays fine if overdue) |
| 5 | Reserve a book (queues reservation if book is currently borrowed) |
| 6 | Cancel a reservation |
| 7 | Undo the last action (borrow, return, reserve, or cancel reservation) |
| **Reports & Notifications** | |
| 8 | Reports — most borrowed books / active borrowers / overdue books |
| 9 | Set book decoration (Decorator): Featured, Recommended, Special edition, or None — enter book ID, then choose 1–4 |
| 10 | Show full notification log |
| 11 | Run due-date & overdue notification check (pushes alerts to registered observers) |
| **Book Management** | |
| 12 | Add a new book (optional: category, ISBN, reviews, tags, edition) |
| 13 | Update an existing book (leave any field blank to keep current value; includes reviews, tags, edition) |
| 14 | Remove a book (blocked if currently borrowed or reserved) |
| **User Management** | |
| 15 | Add a new user |
| 16 | Update an existing user (leave any field blank to keep current value) |
| 17 | Remove a user (blocked if user has active borrows) |
| 0 | Exit |

---

## Business Rules

### Borrowing limits
| Membership | Loan period | Borrow limit |
|------------|-------------|--------------|
| Student    | 14 days     | 5 books      |
| Faculty    | 30 days     | 10 books     |
| Guest      | 7 days      | 2 books      |

### Fines (per day overdue)
| Membership | Fine rate   |
|------------|-------------|
| Student    | LKR 50/day  |
| Faculty    | LKR 20/day  |
| Guest      | LKR 100/day |

---

## Design Patterns

| Pattern | Where applied |
|---------|---------------|
| **State** | `BookState` interface → `AvailableState`, `BorrowedState`, `ReservedState` |
| **Observer** | `Observer` interface → `User` implements it; `NotificationService` manages subscriptions. Users subscribe to `dueSoon` and `overdue` at startup (sample data / new users); they subscribe to `bookAvailable:<bookId>` when they place a reservation (and unsubscribe when they cancel or borrow that hold) |
| **Strategy** | `FineCalculator` interface → `StudentFine`, `FacultyFine`, `GuestFine` |
| **Builder** | `Book.Builder` (required: id, title, author; optional: category, ISBN, reviews, tags, edition) and `User.UserBuilder` |
| **Command** | `Command` interface → `BorrowCommand`, `ReturnCommand`, `ReserveCommand`, `CancelReservationCommand`; `CommandHistory` enables undo |
| **Decorator** | `BookDecorator` abstract class → `FeaturedBook`, `RecommendedBook`, `SpecialEditionBook`; `BookRepository.setDecoration` applies or clears a decoration |

---

## Project Structure

```
src/
├── SLMSApp.java
├── cli/CLI.java
├── commands/
│   ├── Command.java
│   ├── CommandHistory.java
│   ├── BorrowCommand.java
│   ├── ReturnCommand.java
│   ├── ReserveCommand.java
│   └── CancelReservationCommand.java
├── domain/
│   ├── Book.java
│   ├── BookState.java
│   ├── AvailableState.java
│   ├── BorrowedState.java
│   ├── ReservedState.java
│   ├── BookDecorator.java
│   ├── FeaturedBook.java
│   ├── RecommendedBook.java
│   ├── SpecialEditionBook.java
│   ├── BorrowRecord.java
│   ├── User.java
│   ├── Observer.java
│   └── MembershipType.java
├── notify/
│   ├── NotificationService.java
│   └── NotificationScheduler.java
├── repository/
│   ├── BookRepository.java
│   └── UserRepository.java
├── service/
│   ├── LibraryService.java
│   └── ReportService.java
└── strategy/
    ├── FineCalculator.java
    ├── StudentFine.java
    ├── FacultyFine.java
    └── GuestFine.java
```

---

## Sample Data (loaded at startup)

**Books:** B001 — Design Patterns (sample optional Builder fields: reviews, tags, edition), B002 — Clean Code, B003 — Introduction to Algorithms

**Users:** U100 — Luke (STUDENT), U101 — Ashton (FACULTY), U102 — Calum (GUEST)

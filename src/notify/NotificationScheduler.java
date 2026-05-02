package notify;

import domain.BorrowRecord;
import service.LibraryService;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Scans all active borrow records and fires Observer notifications for:
 * - Books due within the next 3 days  (topic: "dueSoon")
 * - Books that are already overdue     (topic: "overdue")
 *
 * Call checkAndNotify() at startup (and optionally on a schedule) to push
 * alerts to any Observer registered on those topics.
 */
public class NotificationScheduler {

    private static final int DUE_SOON_DAYS = 3;

    private final LibraryService lib;

    public NotificationScheduler(LibraryService lib) {
        this.lib = lib;
    }

    /**
     * Iterates every open borrow record and fires the appropriate notification
     * topic so registered Observers (e.g. User) receive the alert.
     */
    public void checkAndNotify() {
        LocalDate today = LocalDate.now();
        List<BorrowRecord> records = lib.borrowRecords;

        int dueSoonCount = 0;
        int overdueCount = 0;

        for (BorrowRecord r : records) {
            if (r.returnDate != null) continue;

            long daysUntilDue = ChronoUnit.DAYS.between(today, r.dueDate);

            if (daysUntilDue < 0) {
                // Already overdue
                long daysLate = Math.abs(daysUntilDue);
                lib.notificationService.notify(
                        "overdue",
                        "OVERDUE: User " + r.userId + " — book " + r.bookId +
                        " was due on " + r.dueDate + " (" + daysLate + " day(s) late)"
                );
                overdueCount++;

            } else if (daysUntilDue <= DUE_SOON_DAYS) {
                // Due within the warning window
                lib.notificationService.notify(
                        "dueSoon",
                        "DUE SOON: User " + r.userId + " — book " + r.bookId +
                        " is due on " + r.dueDate +
                        (daysUntilDue == 0 ? " (today!)" : " (in " + daysUntilDue + " day(s))")
                );
                dueSoonCount++;
            }
        }

        System.out.println("[Notification check] Due-soon alerts: " + dueSoonCount
                + " | Overdue alerts: " + overdueCount);
    }
}

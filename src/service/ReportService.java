package service;

import domain.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class ReportService {

    private final LibraryService lib;

    public ReportService(LibraryService lib) {
        this.lib = lib;
    }

    public List<String> reportMostBorrowed() {
        Map<String,Integer> counts = new HashMap<>();

        for (BorrowRecord r : lib.borrowRecords) {
            counts.put(r.bookId, counts.getOrDefault(r.bookId, 0) + 1);
        }

        List<Map.Entry<String,Integer>> list = new ArrayList<>(counts.entrySet());
        list.sort((a,b)->b.getValue() - a.getValue());

        List<String> out = new ArrayList<>();

        for (var e : list) {
            Book b = lib.bookRepo.get(e.getKey());
            out.add(e.getKey() + " | " + (b == null ? "-" : b.getTitle()) + " | times=" + e.getValue());
        }

        return out;
    }

    public List<String> reportActiveBorrowers() {
        Map<String,Long> counts = new HashMap<>();

        for (BorrowRecord r : lib.borrowRecords) {
            if (r.returnDate != null) continue;
            counts.put(r.userId, counts.getOrDefault(r.userId, 0L) + 1);
        }

        List<Map.Entry<String,Long>> list = new ArrayList<>(counts.entrySet());
        list.sort((a,b)-> Long.compare(b.getValue(), a.getValue()));

        List<String> out = new ArrayList<>();

        for (var e : list) {
            User u = lib.userRepo.get(e.getKey());
            out.add(e.getKey() + " | " + (u == null ? "-" : u.toString()) + " | activeBorrows=" + e.getValue());
        }

        return out;
    }

    public List<String> reportOverdueBooks() {
        LocalDate today = LocalDate.now();
        List<String> out = new ArrayList<>();

        for (BorrowRecord r : lib.borrowRecords) {
            if (r.returnDate == null && r.dueDate.isBefore(today)) {
                Book b = lib.bookRepo.get(r.bookId);
                long late = ChronoUnit.DAYS.between(r.dueDate, today);

                out.add(r.bookId + " | " + (b == null ? "-" : b.getTitle()) +
                        " | borrower=" + r.userId +
                        " | due=" + r.dueDate +
                        " | daysLate=" + late);
            }
        }
        return out;
    }
}

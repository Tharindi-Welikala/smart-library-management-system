package domain;

import service.LibraryService;

public interface BookState {
    boolean borrow(Book book, String userId, LibraryService lib);
    boolean returnBook(Book book, String userId, LibraryService lib);
    boolean reserve(Book book, String userId, LibraryService lib);
    String getName();
}

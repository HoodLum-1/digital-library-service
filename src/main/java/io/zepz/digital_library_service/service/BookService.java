package io.zepz.digital_library_service.service;



import io.zepz.digital_library_service.dto.BookRequest;
import io.zepz.digital_library_service.dto.BookResponse;
import io.zepz.digital_library_service.model.Genre;

import java.util.List;

public interface BookService {
    BookResponse createBook(BookRequest bookRequest);
    BookResponse getBookByIsbn(String isbn);
    List<BookResponse> getAllBooks();
    List<BookResponse> getBooksByAuthor(String author);
    List<BookResponse> getBooksByGenre(Genre genre);
    List<BookResponse> searchBooks(String keyword);
    BookResponse updateBook(String isbn, BookRequest bookRequest);
    void deleteBook(String isbn);
    BookResponse lendBook(String isbn);
    BookResponse returnBook(String isbn);
}
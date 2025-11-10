package io.zepz.digital_library_service.service;

import io.zepz.digital_library_service.dto.BookRequest;
import io.zepz.digital_library_service.dto.BookResponse;
import io.zepz.digital_library_service.exception.BookNotFoundException;
import io.zepz.digital_library_service.exception.DuplicateIsbnException;
import io.zepz.digital_library_service.exception.InvalidBookDataException;
import io.zepz.digital_library_service.model.Book;
import io.zepz.digital_library_service.model.Genre;
import io.zepz.digital_library_service.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookServiceImpl implements BookService {
    
    private final BookRepository bookRepository;
    
    @Override
    @Transactional
    public BookResponse createBook(BookRequest bookRequest) {
        log.info("Creating new book with ISBN: {}", bookRequest.getIsbn());
        
        if (bookRepository.existsByIsbn(bookRequest.getIsbn())) {
            throw new DuplicateIsbnException(bookRequest.getIsbn());
        }
        
        Book book = Book.builder()
                .isbn(bookRequest.getIsbn())
                .title(bookRequest.getTitle())
                .author(bookRequest.getAuthor())
                .publicationYear(bookRequest.getPublicationYear())
                .genre(bookRequest.getGenre())
                .copiesAvailable(bookRequest.getCopiesAvailable())
                .build();
        
        Book savedBook = bookRepository.save(book);
        log.info("Book created successfully with ISBN: {}", savedBook.getIsbn());
        
        return mapToBookResponse(savedBook);
    }
    
    @Override
    @Transactional(readOnly = true)
    public BookResponse getBookByIsbn(String isbn) {
        log.info("Fetching book with ISBN: {}", isbn);
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BookNotFoundException(isbn));
        return mapToBookResponse(book);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<BookResponse> getAllBooks() {
        log.info("Fetching all books");
        return bookRepository.findAll().stream()
                .map(this::mapToBookResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<BookResponse> getBooksByAuthor(String author) {
        log.info("Fetching books by author: {}", author);
        return bookRepository.findByAuthorContainingIgnoreCase(author).stream()
                .map(this::mapToBookResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<BookResponse> getBooksByGenre(Genre genre) {
        log.info("Fetching books by genre: {}", genre);
        return bookRepository.findByGenre(genre).stream()
                .map(this::mapToBookResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<BookResponse> searchBooks(String keyword) {
        log.info("Searching books with keyword: {}", keyword);
        return bookRepository.findByTitleOrAuthorContaining(keyword).stream()
                .map(this::mapToBookResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public BookResponse updateBook(String isbn, BookRequest bookRequest) {
        log.info("Updating book with ISBN: {}", isbn);
        
        Book existingBook = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BookNotFoundException(isbn));
        
        // Check if ISBN is being changed to one that already exists (excluding current book)
        if (!isbn.equals(bookRequest.getIsbn()) && bookRepository.existsByIsbn(bookRequest.getIsbn())) {
            throw new DuplicateIsbnException(bookRequest.getIsbn());
        }
        
        existingBook.setTitle(bookRequest.getTitle());
        existingBook.setAuthor(bookRequest.getAuthor());
        existingBook.setPublicationYear(bookRequest.getPublicationYear());
        existingBook.setGenre(bookRequest.getGenre());
        existingBook.setCopiesAvailable(bookRequest.getCopiesAvailable());
        
        if (!isbn.equals(bookRequest.getIsbn())) {
            bookRepository.delete(existingBook);
            existingBook.setIsbn(bookRequest.getIsbn());
        }
        
        Book updatedBook = bookRepository.save(existingBook);
        log.info("Book updated successfully with ISBN: {}", updatedBook.getIsbn());
        
        return mapToBookResponse(updatedBook);
    }
    
    @Override
    @Transactional
    public void deleteBook(String isbn) {
        log.info("Deleting book with ISBN: {}", isbn);
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BookNotFoundException(isbn));
        bookRepository.delete(book);
        log.info("Book deleted successfully with ISBN: {}", isbn);
    }
    
    @Override
    @Transactional
    public BookResponse lendBook(String isbn) {
        log.info("Lending book with ISBN: {}", isbn);
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BookNotFoundException(isbn));
        
        if (book.getCopiesAvailable() <= 0) {
            throw new InvalidBookDataException("No copies available for lending");
        }
        
        book.setCopiesAvailable(book.getCopiesAvailable() - 1);
        Book updatedBook = bookRepository.save(book);
        log.info("Book lent successfully. Remaining copies: {}", updatedBook.getCopiesAvailable());
        
        return mapToBookResponse(updatedBook);
    }
    
    @Override
    @Transactional
    public BookResponse returnBook(String isbn) {
        log.info("Returning book with ISBN: {}", isbn);
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BookNotFoundException(isbn));
        
        book.setCopiesAvailable(book.getCopiesAvailable() + 1);
        Book updatedBook = bookRepository.save(book);
        log.info("Book returned successfully. Available copies: {}", updatedBook.getCopiesAvailable());
        
        return mapToBookResponse(updatedBook);
    }
    
    private BookResponse mapToBookResponse(Book book) {
        return BookResponse.builder()
                .isbn(book.getIsbn())
                .title(book.getTitle())
                .author(book.getAuthor())
                .publicationYear(book.getPublicationYear())
                .genre(book.getGenre())
                .copiesAvailable(book.getCopiesAvailable())
                .build();
    }
}
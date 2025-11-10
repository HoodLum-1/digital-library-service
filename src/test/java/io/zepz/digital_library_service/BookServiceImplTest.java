package io.zepz.digital_library_service;

import io.zepz.digital_library_service.dto.BookRequest;
import io.zepz.digital_library_service.dto.BookResponse;
import io.zepz.digital_library_service.exception.BookNotFoundException;
import io.zepz.digital_library_service.exception.DuplicateIsbnException;
import io.zepz.digital_library_service.exception.InvalidBookDataException;
import io.zepz.digital_library_service.model.Book;
import io.zepz.digital_library_service.model.Genre;
import io.zepz.digital_library_service.repository.BookRepository;
import io.zepz.digital_library_service.service.BookServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceImplTest {
    
    @Mock
    private BookRepository bookRepository;
    
    @InjectMocks
    private BookServiceImpl bookService;
    
    private BookRequest bookRequest;
    private Book book;
    
    @BeforeEach
    void setUp() {
        bookRequest = BookRequest.builder()
                .isbn("9780451524935")
                .title("1984")
                .author("George Orwell")
                .publicationYear(1949)
                .genre(Genre.FICTION)
                .copiesAvailable(5)
                .build();
        
        book = Book.builder()
                .isbn("9780451524935")
                .title("1984")
                .author("George Orwell")
                .publicationYear(1949)
                .genre(Genre.FICTION)
                .copiesAvailable(5)
                .build();
    }
    
    @Test
    void createBook_Success() {
        when(bookRepository.existsByIsbn(bookRequest.getIsbn())).thenReturn(false);
        when(bookRepository.save(any(Book.class))).thenReturn(book);
        
        BookResponse result = bookService.createBook(bookRequest);
        
        assertNotNull(result);
        assertEquals(bookRequest.getIsbn(), result.getIsbn());
        assertEquals(bookRequest.getTitle(), result.getTitle());
        verify(bookRepository, times(1)).save(any(Book.class));
    }
    
    @Test
    void createBook_DuplicateIsbn_ThrowsException() {
        when(bookRepository.existsByIsbn(bookRequest.getIsbn())).thenReturn(true);
        
        assertThrows(DuplicateIsbnException.class, () -> bookService.createBook(bookRequest));
        verify(bookRepository, never()).save(any(Book.class));
    }
    
    @Test
    void getBookByIsbn_Success() {
        when(bookRepository.findByIsbn("9780451524935")).thenReturn(Optional.of(book));
        
        BookResponse result = bookService.getBookByIsbn("9780451524935");
        
        assertNotNull(result);
        assertEquals(book.getIsbn(), result.getIsbn());
        assertEquals(book.getTitle(), result.getTitle());
    }
    
    @Test
    void getBookByIsbn_NotFound_ThrowsException() {
        when(bookRepository.findByIsbn("invalid-isbn")).thenReturn(Optional.empty());
        
        assertThrows(BookNotFoundException.class, () -> bookService.getBookByIsbn("invalid-isbn"));
    }
    
    @Test
    void getAllBooks_Success() {
        Book book2 = Book.builder()
                .isbn("9780061120084")
                .title("To Kill a Mockingbird")
                .author("Harper Lee")
                .publicationYear(1960)
                .genre(Genre.FICTION)
                .copiesAvailable(3)
                .build();
        
        when(bookRepository.findAll()).thenReturn(Arrays.asList(book, book2));
        
        List<BookResponse> result = bookService.getAllBooks();
        
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(bookRepository, times(1)).findAll();
    }
    
    @Test
    void lendBook_Success() {
        when(bookRepository.findByIsbn("9780451524935")).thenReturn(Optional.of(book));
        when(bookRepository.save(any(Book.class))).thenReturn(book);
        
        BookResponse result = bookService.lendBook("9780451524935");
        
        assertNotNull(result);
        verify(bookRepository, times(1)).save(any(Book.class));
    }
    
    @Test
    void lendBook_NoCopiesAvailable_ThrowsException() {
        book.setCopiesAvailable(0);
        when(bookRepository.findByIsbn("9780451524935")).thenReturn(Optional.of(book));
        
        assertThrows(InvalidBookDataException.class, () -> bookService.lendBook("9780451524935"));
        verify(bookRepository, never()).save(any(Book.class));
    }
    
    @Test
    void returnBook_Success() {
        book.setCopiesAvailable(4);
        when(bookRepository.findByIsbn("9780451524935")).thenReturn(Optional.of(book));
        when(bookRepository.save(any(Book.class))).thenReturn(book);
        
        BookResponse result = bookService.returnBook("9780451524935");
        
        assertNotNull(result);
        verify(bookRepository, times(1)).save(any(Book.class));
    }
}
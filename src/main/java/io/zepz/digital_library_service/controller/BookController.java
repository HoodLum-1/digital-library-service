package io.zepz.digital_library_service.controller;

import io.zepz.digital_library_service.dto.BookRequest;
import io.zepz.digital_library_service.dto.BookResponse;
import io.zepz.digital_library_service.model.Genre;
import io.zepz.digital_library_service.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {
    
    private final BookService bookService;
    
    @PostMapping
    public ResponseEntity<BookResponse> createBook(@Valid @RequestBody BookRequest bookRequest) {
        BookResponse createdBook = bookService.createBook(bookRequest);
        return new ResponseEntity<>(createdBook, HttpStatus.CREATED);
    }
    
    @GetMapping("/{isbn}")
    public ResponseEntity<BookResponse> getBookByIsbn(@PathVariable String isbn) {
        BookResponse book = bookService.getBookByIsbn(isbn);
        return ResponseEntity.ok(book);
    }
    
    @GetMapping
    public ResponseEntity<List<BookResponse>> getAllBooks(
            @RequestParam(required = false) String author,
            @RequestParam(required = false) Genre genre,
            @RequestParam(required = false) String search) {
        
        if (author != null) {
            return ResponseEntity.ok(bookService.getBooksByAuthor(author));
        } else if (genre != null) {
            return ResponseEntity.ok(bookService.getBooksByGenre(genre));
        } else if (search != null) {
            return ResponseEntity.ok(bookService.searchBooks(search));
        } else {
            return ResponseEntity.ok(bookService.getAllBooks());
        }
    }
    
    @PutMapping("/{isbn}")
    public ResponseEntity<BookResponse> updateBook(
            @PathVariable String isbn, 
            @Valid @RequestBody BookRequest bookRequest) {
        BookResponse updatedBook = bookService.updateBook(isbn, bookRequest);
        return ResponseEntity.ok(updatedBook);
    }
    
    @DeleteMapping("/{isbn}")
    public ResponseEntity<Void> deleteBook(@PathVariable String isbn) {
        bookService.deleteBook(isbn);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/{isbn}/lend")
    public ResponseEntity<BookResponse> lendBook(@PathVariable String isbn) {
        BookResponse updatedBook = bookService.lendBook(isbn);
        return ResponseEntity.ok(updatedBook);
    }
    
    @PostMapping("/{isbn}/return")
    public ResponseEntity<BookResponse> returnBook(@PathVariable String isbn) {
        BookResponse updatedBook = bookService.returnBook(isbn);
        return ResponseEntity.ok(updatedBook);
    }
}
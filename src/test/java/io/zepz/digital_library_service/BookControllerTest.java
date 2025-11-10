package io.zepz.digital_library_service;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.zepz.digital_library_service.controller.BookController;
import io.zepz.digital_library_service.dto.BookRequest;
import io.zepz.digital_library_service.dto.BookResponse;
import io.zepz.digital_library_service.model.Genre;
import io.zepz.digital_library_service.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
class BookControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private BookService bookService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Test
    void createBook_Success() throws Exception {
        BookRequest bookRequest = BookRequest.builder()
                .isbn("9780451524935")
                .title("1984")
                .author("George Orwell")
                .publicationYear(1949)
                .genre(Genre.FICTION)
                .copiesAvailable(5)
                .build();
        
        BookResponse bookResponse = BookResponse.builder()
                .isbn("9780451524935")
                .title("1984")
                .author("George Orwell")
                .publicationYear(1949)
                .genre(Genre.FICTION)
                .copiesAvailable(5)
                .build();
        
        when(bookService.createBook(any(BookRequest.class))).thenReturn(bookResponse);
        
        mockMvc.perform(post("/api/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(bookRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.isbn").value("9780451524935"))
                .andExpect(jsonPath("$.title").value("1984"));
    }
    
    @Test
    void createBook_InvalidData_ReturnsBadRequest() throws Exception {
        BookRequest invalidRequest = BookRequest.builder()
                .isbn("invalid") // Invalid ISBN format
                .title("")
                .author("")
                .publicationYear(1300) // Invalid year
                .genre(null)
                .copiesAvailable(-1) // Invalid copies
                .build();
        
        mockMvc.perform(post("/api/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    void getBookByIsbn_Success() throws Exception {
        BookResponse bookResponse = BookResponse.builder()
                .isbn("9780451524935")
                .title("1984")
                .author("George Orwell")
                .publicationYear(1949)
                .genre(Genre.FICTION)
                .copiesAvailable(5)
                .build();
        
        when(bookService.getBookByIsbn("9780451524935")).thenReturn(bookResponse);
        
        mockMvc.perform(get("/api/books/9780451524935"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isbn").value("9780451524935"))
                .andExpect(jsonPath("$.title").value("1984"));
    }
    
    @Test
    void getAllBooks_Success() throws Exception {
        BookResponse book1 = BookResponse.builder()
                .isbn("9780451524935")
                .title("1984")
                .author("George Orwell")
                .publicationYear(1949)
                .genre(Genre.FICTION)
                .copiesAvailable(5)
                .build();
        
        BookResponse book2 = BookResponse.builder()
                .isbn("9780061120084")
                .title("To Kill a Mockingbird")
                .author("Harper Lee")
                .publicationYear(1960)
                .genre(Genre.FICTION)
                .copiesAvailable(3)
                .build();
        
        List<BookResponse> books = Arrays.asList(book1, book2);
        
        when(bookService.getAllBooks()).thenReturn(books);
        
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].isbn").value("9780451524935"))
                .andExpect(jsonPath("$[1].isbn").value("9780061120084"));
    }
    
    @Test
    void updateBook_Success() throws Exception {
        BookRequest bookRequest = BookRequest.builder()
                .isbn("9780451524935")
                .title("1984 - Updated")
                .author("George Orwell")
                .publicationYear(1949)
                .genre(Genre.FICTION)
                .copiesAvailable(3)
                .build();
        
        BookResponse bookResponse = BookResponse.builder()
                .isbn("9780451524935")
                .title("1984 - Updated")
                .author("George Orwell")
                .publicationYear(1949)
                .genre(Genre.FICTION)
                .copiesAvailable(3)
                .build();
        
        when(bookService.updateBook(eq("9780451524935"), any(BookRequest.class))).thenReturn(bookResponse);
        
        mockMvc.perform(put("/api/books/9780451524935")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(bookRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("1984 - Updated"))
                .andExpect(jsonPath("$.copiesAvailable").value(3));
    }
    
    @Test
    void lendBook_Success() throws Exception {
        BookResponse bookResponse = BookResponse.builder()
                .isbn("9780451524935")
                .title("1984")
                .author("George Orwell")
                .publicationYear(1949)
                .genre(Genre.FICTION)
                .copiesAvailable(4)
                .build();
        
        when(bookService.lendBook("9780451524935")).thenReturn(bookResponse);
        
        mockMvc.perform(post("/api/books/9780451524935/lend"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.copiesAvailable").value(4));
    }
    
    @Test
    void returnBook_Success() throws Exception {
        BookResponse bookResponse = BookResponse.builder()
                .isbn("9780451524935")
                .title("1984")
                .author("George Orwell")
                .publicationYear(1949)
                .genre(Genre.FICTION)
                .copiesAvailable(6)
                .build();
        
        when(bookService.returnBook("9780451524935")).thenReturn(bookResponse);
        
        mockMvc.perform(post("/api/books/9780451524935/return"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.copiesAvailable").value(6));
    }
}
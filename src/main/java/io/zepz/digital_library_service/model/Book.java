package io.zepz.digital_library_service.model;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Entity
@Table(name = "book")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Book {
    
    @Id
    @NotBlank(message = "ISBN is required")
    @Pattern(regexp = "^[0-9]{13}$", message = "ISBN must be exactly 13 digits")
    @Column(name = "isbn", unique = true, nullable = false, length = 13)
    private String isbn;
    
    @NotBlank(message = "Title is required")
    @Column(name = "title", nullable = false)
    private String title;
    
    @NotBlank(message = "Author is required")
    @Column(name = "author", nullable = false)
    private String author;
    
    @NotNull(message = "Publication year is required")
    @Min(value = 1400, message = "Publication year must be after 1400")
    @Max(value = 2100, message = "Publication year must be a reasonable value")
    @Column(name = "publication_year", nullable = false)
    private Integer publicationYear;
    
    @Enumerated(EnumType.STRING)
    @NotNull(message = "Genre is required")
    @Column(name = "genre", nullable = false)
    private Genre genre;
    
    @NotNull(message = "Copies available is required")
    @Min(value = 0, message = "Copies available cannot be negative")
    @Column(name = "copies_available", nullable = false)
    private Integer copiesAvailable;
}
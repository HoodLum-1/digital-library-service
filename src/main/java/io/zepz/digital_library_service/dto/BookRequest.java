package io.zepz.digital_library_service.dto;

import io.zepz.digital_library_service.model.Genre;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookRequest {
    
    @NotBlank(message = "ISBN is required")
    @Pattern(regexp = "^[0-9]{13}$", message = "ISBN must be exactly 13 digits")
    private String isbn;
    
    @NotBlank(message = "Title is required")
    private String title;
    
    @NotBlank(message = "Author is required")
    private String author;
    
    @NotNull(message = "Publication year is required")
    @Min(value = 1400, message = "Publication year must be after 1400")
    @Max(value = 2100, message = "Publication year must be a reasonable value")
    private Integer publicationYear;
    
    @NotNull(message = "Genre is required")
    private Genre genre;
    
    @NotNull(message = "Copies available is required")
    @Min(value = 0, message = "Copies available cannot be negative")
    private Integer copiesAvailable;
}
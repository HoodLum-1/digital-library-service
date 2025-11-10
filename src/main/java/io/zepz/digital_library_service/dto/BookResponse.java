package io.zepz.digital_library_service.dto;

import io.zepz.digital_library_service.model.Genre;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookResponse {
    private String isbn;
    private String title;
    private String author;
    private Integer publicationYear;
    private Genre genre;
    private Integer copiesAvailable;
}
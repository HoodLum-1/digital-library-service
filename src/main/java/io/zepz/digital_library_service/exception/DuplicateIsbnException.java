package io.zepz.digital_library_service.exception;

public class DuplicateIsbnException extends RuntimeException {
    public DuplicateIsbnException(String isbn) {
        super("Book with ISBN '" + isbn + "' already exists");
    }
}
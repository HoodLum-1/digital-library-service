-- Generate sample data for testing"""
--     data_sql = """-- Sample books data
INSERT INTO book (isbn, title, author, publication_year, genre, copies_available) VALUES
('9780451524935', '1984', 'George Orwell', 1949, 'FICTION', 5),
('9780061120084', 'To Kill a Mockingbird', 'Harper Lee', 1960, 'FICTION', 3),
('9780544003415', 'The Lord of thee Rings', 'J.R.R. Tolkien', 1954, 'FANTASY', 2),
('9780141439518', 'Pride and Prejudice', 'Jane Austen', 1813, 'FICTION', 4),
('9780553296983', 'Foundation', 'Isaac Asimov', 1951, 'SCIENCE', 3),
('9780684830421', 'The Origin of Species', 'Charles Darwin', 1859, 'SCIENCE', 1),
('9780399501487', 'Lord of the Flies', 'William Golding', 1954, 'FICTION', 2);
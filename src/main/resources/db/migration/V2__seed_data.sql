INSERT INTO books (title, type, quantity) VALUES
    ('Chí Phèo', 'NOVEL', 3),
    ('Toán 12', 'TEXTBOOK', 5),
    ('Doraemon', 'COMIC', 1);

INSERT INTO book_authors (book_id, author_name)
SELECT book_id, 'Nam Cao' FROM books WHERE title = 'Chí Phèo';

INSERT INTO book_authors (book_id, author_name)
SELECT book_id, 'Bộ GD&ĐT' FROM books WHERE title = 'Toán 12';

INSERT INTO book_authors (book_id, author_name)
SELECT book_id, 'Fujiko F. Fujio' FROM books WHERE title = 'Doraemon';

INSERT INTO members (name) VALUES
    ('Nguyễn Văn An'),
    ('Trần Thị Bình'),
    ('Lê Hoàng Cường');

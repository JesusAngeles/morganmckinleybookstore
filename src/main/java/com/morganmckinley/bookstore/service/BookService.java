package com.morganmckinley.bookstore.service;

import com.morganmckinley.bookstore.entity.AuthorEntity;
import com.morganmckinley.bookstore.entity.BookEntity;
import com.morganmckinley.bookstore.exception.BookAlreadyExistsException;
import com.morganmckinley.bookstore.exception.BookNotFoundException;
import com.morganmckinley.bookstore.mapper.BookMapper;
import com.morganmckinley.bookstore.model.Author;
import com.morganmckinley.bookstore.model.Book;
import com.morganmckinley.bookstore.model.BookInput;
import com.morganmckinley.bookstore.repository.AuthorRepository;
import com.morganmckinley.bookstore.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final BookMapper mapper;

    public BookService(BookRepository bookRepository,
                       AuthorRepository authorRepository,
                       BookMapper mapper) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<Book> search(String title, String author) {
        String t = (title == null || title.isBlank()) ? null : title;
        String a = (author == null || author.isBlank()) ? null : author;
        return bookRepository.search(t, a).stream()
                .map(mapper::toApi)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Book findByIsbn(String isbn) {
        BookEntity entity = bookRepository.findById(isbn)
                .orElseThrow(() -> new BookNotFoundException(isbn));
        return mapper.toApi(entity);
    }

    public Book create(BookInput input) {
        if (bookRepository.existsById(input.getIsbn())) {
            throw new BookAlreadyExistsException(input.getIsbn());
        }
        BookEntity entity = mapper.toEntity(input);
        entity.setAuthors(resolveAuthors(input.getAuthors()));
        BookEntity saved = bookRepository.save(entity);
        return mapper.toApi(saved);
    }

    public Book update(String isbn, BookInput input) {
        BookEntity existing = bookRepository.findById(isbn)
                .orElseThrow(() -> new BookNotFoundException(isbn));
        existing.setTitle(input.getTitle());
        existing.setYear(input.getYear());
        existing.setPrice(input.getPrice());
        existing.setGenre(input.getGenre());
        existing.setAuthors(resolveAuthors(input.getAuthors()));
        BookEntity saved = bookRepository.save(existing);
        return mapper.toApi(saved);
    }

    public void delete(String isbn) {
        if (!bookRepository.existsById(isbn)) {
            throw new BookNotFoundException(isbn);
        }
        bookRepository.deleteById(isbn);
    }

    private Set<AuthorEntity> resolveAuthors(List<Author> authors) {
        Set<AuthorEntity> result = new LinkedHashSet<>();
        if (authors == null) {
            return result;
        }
        for (Author a : authors) {
            AuthorEntity entity = authorRepository.findByName(a.getName())
                    .map(existing -> {
                        if (a.getBirthday() != null) {
                            existing.setBirthday(a.getBirthday());
                        }
                        return existing;
                    })
                    .orElseGet(() -> new AuthorEntity(a.getName(), a.getBirthday()));
            result.add(entity);
        }
        return result;
    }
}

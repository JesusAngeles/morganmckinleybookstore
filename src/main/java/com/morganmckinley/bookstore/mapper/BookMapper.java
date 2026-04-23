package com.morganmckinley.bookstore.mapper;

import com.morganmckinley.bookstore.entity.AuthorEntity;
import com.morganmckinley.bookstore.entity.BookEntity;
import com.morganmckinley.bookstore.model.Author;
import com.morganmckinley.bookstore.model.Book;
import com.morganmckinley.bookstore.model.BookInput;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class BookMapper {

    public Book toApi(BookEntity entity) {
        if (entity == null) {
            return null;
        }
        Book book = new Book();
        book.setIsbn(entity.getIsbn());
        book.setTitle(entity.getTitle());
        book.setYear(entity.getYear());
        book.setPrice(entity.getPrice());
        book.setGenre(entity.getGenre());
        List<Author> authors = entity.getAuthors().stream()
                .map(this::toApi)
                .collect(Collectors.toList());
        book.setAuthors(authors);
        return book;
    }

    public Author toApi(AuthorEntity entity) {
        if (entity == null) {
            return null;
        }
        Author author = new Author();
        author.setName(entity.getName());
        author.setBirthday(entity.getBirthday());
        return author;
    }

    public BookEntity toEntity(BookInput input) {
        if (input == null) {
            return null;
        }
        BookEntity entity = new BookEntity();
        entity.setIsbn(input.getIsbn());
        entity.setTitle(input.getTitle());
        entity.setYear(input.getYear());
        entity.setPrice(input.getPrice());
        entity.setGenre(input.getGenre());
        Set<AuthorEntity> authors = input.getAuthors().stream()
                .map(this::toEntity)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        entity.setAuthors(authors);
        return entity;
    }

    public AuthorEntity toEntity(Author author) {
        if (author == null) {
            return null;
        }
        return new AuthorEntity(author.getName(), author.getBirthday());
    }
}

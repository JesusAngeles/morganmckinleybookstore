package com.morganmckinley.bookstore.repository;

import com.morganmckinley.bookstore.entity.BookEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<BookEntity, String> {

    @Query("""
           SELECT DISTINCT b
           FROM BookEntity b LEFT JOIN b.authors a
           WHERE (:title IS NULL OR b.title = :title)
             AND (:author IS NULL OR a.name = :author)
           """)
    List<BookEntity> search(@Param("title") String title, @Param("author") String author);
}

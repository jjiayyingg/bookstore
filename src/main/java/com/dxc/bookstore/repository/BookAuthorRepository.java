package com.dxc.bookstore.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.dxc.bookstore.entity.BookAuthor;
import com.dxc.bookstore.entity.BookAuthorId;

@Repository
public interface BookAuthorRepository extends JpaRepository<BookAuthor, BookAuthorId> {

    List<BookAuthor> findByIdBookId(Long bookId);
}

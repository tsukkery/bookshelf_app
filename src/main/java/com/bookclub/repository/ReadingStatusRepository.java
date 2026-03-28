package com.bookclub.repository;

import com.bookclub.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReadingStatusRepository extends JpaRepository<Book, Long> {

}

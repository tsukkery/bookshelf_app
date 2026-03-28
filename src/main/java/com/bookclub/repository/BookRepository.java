package com.bookclub.repository;

import com.bookclub.entity.Book;
import com.bookclub.entity.Review;
import com.bookclub.entity.User;
import com.bookclub.entity.UserGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface BookRepository extends JpaRepository<Book, Long> {

}


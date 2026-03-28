package com.bookclub.repository;

import com.bookclub.entity.Book;
import com.bookclub.entity.BookList;
import com.bookclub.entity.BookListEntry;
import com.bookclub.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookListEntryRepository extends JpaRepository<BookListEntry, Long> {

    @Modifying
    @Query("delete from BookListEntry t where t.id = ?1")
    void delete(Long entityId);

}


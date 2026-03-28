package com.bookclub.repository;

import com.bookclub.entity.BookList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface BookListRepository extends JpaRepository<BookList, Long> {
    @Modifying
    @Query("delete from BookList t where t.id = ?1")
    void delete(Long entityId);
}

package com.bookclub.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Entity
@Table(name = "book_list_entry")
@Getter
@Setter
@ToString
public class BookListEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "book_list_id", nullable = false)
    private BookList bookList;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Column(name = "added_at", nullable = false)
    private LocalDateTime date;

    public BookListEntry(BookList bookList, Book book, LocalDateTime date) {
        this.bookList = bookList;
        this.book = book;
        this.date = date;
    }

    public BookListEntry() {

    }
}

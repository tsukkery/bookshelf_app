package com.bookclub.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "book_list")
@Getter
@Setter
public class BookList {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_id", nullable = false)
    private User creator;

    @Column(length = 64)
    private String name;

    @OneToMany(mappedBy = "bookList", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<BookListEntry> entries = new ArrayList<>();

    public BookList(User creator, String name) {
        this.creator = creator;
        this.name = name;
    }

    public BookList() {

    }
}

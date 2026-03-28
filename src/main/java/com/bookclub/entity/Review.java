package com.bookclub.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "reviews")
@Getter
@Setter
public class Review {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Column(length = 2000)
    private String content;

    @Column(nullable = false)
    private Integer rating; // от 1 до 5

    @Column(name = "created_at", nullable = false)
    private LocalDateTime date;

    public Review(User user, Book book, String content, Integer rating, LocalDateTime date) {
        this.user = user;
        this.book = book;
        this.content = content;
        this.rating = rating;
        this.date = date;
    }

    public Review() {

    }
}
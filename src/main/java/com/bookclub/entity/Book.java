package com.bookclub.entity;

import com.bookclub.controller.PageController;
import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "books")
@Data
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String author;

    @Column(nullable = true)
    private String isbn;

    @Column(nullable = false, length = 1000)
    private String description;

    private String coverImage;

    private String genres;

    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL)
    private List<Review> reviews = new ArrayList<>();

    public Book() {
    }

    public Book(String title, String author, String description, String genres) {
        this(title, author, description, null, genres);
    }

    public Book(String title, String author, String description, String coverImage, String genres) {
        this.title = title;
        this.author = author;
        this.description = description;
        this.coverImage = coverImage;
        this.genres = genres;
    }

    public PageController.BookDto toBookDto() {
        return new PageController.BookDto(getId(), getTitle(), getAuthor(), getDescription(), calcAverageRating(), reviews.size(), null, getGenres());
    }

    private double calcAverageRating() {
        double r = 0;
        for (Review review : reviews) {
            r += review.getRating();
        }
        double ret = r / reviews.size();
        if (Double.isNaN(ret)) return 0;
        return ret;
    }
}
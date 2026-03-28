package com.bookclub.service;

import com.bookclub.entity.Book;
import com.bookclub.entity.Review;
import com.bookclub.repository.BookRepository;
import com.bookclub.repository.ReviewRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class ReviewService {
    private final ReviewRepository repository;

    @Transactional
    public void put(Review book) {
        repository.saveAndFlush(book);
    }

    public long count() {
        return repository.count();
    }

    public Review get(Long id) {
        return repository.findById(id).orElse(null);
    }

    public boolean containsKey(Long id) {
        return repository.existsById(id);
    }

    public Iterable<Review> all() {
        return repository.findAll();
    }
}

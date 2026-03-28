package com.bookclub.service;

import com.bookclub.entity.Book;
import com.bookclub.repository.BookRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class BookService {
    private final BookRepository repository;

    @Transactional
    public Book put(Book book) {
        return repository.saveAndFlush(book);
    }

    public long count() {
        return repository.count();
    }

    public Book get(Long id) {
        return repository.findById(id).orElse(null);
    }

    public boolean containsKey(Long id) {
        return repository.existsById(id);
    }

    public Iterable<Book> all() {
        return repository.findAll();
    }
}

package com.bookclub.service;

import com.bookclub.entity.Book;
import com.bookclub.entity.BookList;
import com.bookclub.entity.BookListEntry;
import com.bookclub.entity.User;
import com.bookclub.repository.BookListEntryRepository;
import com.bookclub.repository.BookListRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
public class BookListEntryService {
    private final BookListEntryRepository repository;

    @Transactional
    public BookListEntry put(BookListEntry bookList) {
        return repository.saveAndFlush(bookList);
    }

    public long count() {
        return repository.count();
    }

    public BookListEntry get(Long id) {
        return repository.findById(id).orElse(null);
    }

    public boolean containsKey(Long id) {
        return repository.existsById(id);
    }

    public List<BookListEntry> all() {
        return repository.findAll();
    }

    @Transactional
    public void remove(BookListEntry entry) {
        BookListEntry managed = repository.findById(entry.getId())
                .orElseThrow();
        repository.delete(managed.getId());
    }

    public void flush() {
        repository.flush();
    }
}

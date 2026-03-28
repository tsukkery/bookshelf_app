package com.bookclub.service;

import com.bookclub.entity.BookList;
import com.bookclub.entity.BookListEntry;
import com.bookclub.repository.BookListEntryRepository;
import com.bookclub.repository.BookListRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class BookListService {
    private final BookListRepository repository;
    private final BookListEntryService bookListEntryService;

    @Transactional
    public BookList put(BookList bookList) {
        return repository.saveAndFlush(bookList);
    }

    public long count() {
        return repository.count();
    }

    public BookList get(Long id) {
        return repository.findById(id).orElse(null);
    }

    public boolean containsKey(Long id) {
        return repository.existsById(id);
    }

    public Iterable<BookList> all() {
        return repository.findAll();
    }

    @Transactional
    public void remove(Long id) {
        BookList list = get(id);
        for (BookListEntry entry : list.getEntries()) {
            bookListEntryService.remove(entry);
        }
        repository.delete(id);
    }

    @Transactional
    public void renameList(Long id, String name) {
        BookList list = get(id);
        list.setName(name);
        put(list);
    }

    public void flush() {
        repository.flush();
    }
}

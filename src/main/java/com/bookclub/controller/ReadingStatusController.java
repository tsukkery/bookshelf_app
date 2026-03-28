package com.bookclub.controller;

import com.bookclub.CustomUserDetails;
import com.bookclub.entity.Book;
import com.bookclub.entity.BookList;
import com.bookclub.entity.BookListEntry;
import com.bookclub.entity.User;
import com.bookclub.repository.BookListEntryRepository;
import com.bookclub.service.BookListEntryService;
import com.bookclub.service.BookListService;
import com.bookclub.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class ReadingStatusController {

    private final BookListService bookLists;
    private final BookListEntryService bookListEntryService;
    private final BookService books;

    @PostMapping("/api/reading-status")
    @Transactional
    public ResponseEntity<?> updateStatus(
            @RequestBody Map<String, String> model,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Book book = books.get(Long.parseLong(model.get("bookId")));
        long status = Long.parseLong(model.get("status"));

        List<BookListEntry> entries = bookListEntryService.all().stream()
                .filter(e -> e.getBookList().getCreator().equals(user.getUser()) &&
                        e.getBook().equals(book))
                .toList();

        if (status != -1) {
            BookList bookList = bookLists.get(status);

            BookListEntry newEntry = new BookListEntry(bookList, book, LocalDateTime.now());
            bookListEntryService.put(newEntry);
        }

        for (BookListEntry entry : entries) {
            BookListEntry managed = bookListEntryService.get(entry.getId());
            bookListEntryService.remove(managed);
        }

        bookListEntryService.flush();

        return ResponseEntity.ok(Map.of("success", true));
    }

}

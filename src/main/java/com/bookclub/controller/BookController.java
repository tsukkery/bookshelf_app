package com.bookclub.controller;

import com.bookclub.CustomUserDetails;
import com.bookclub.entity.Book;
import com.bookclub.entity.Review;
import com.bookclub.service.BookService;
import com.bookclub.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.*;

@Controller
@RequestMapping("/book")
@RequiredArgsConstructor
public class BookController {

    private final BookService books;
    private final ReviewService reviews;

    @PostMapping("/{id}/review")
    public ResponseEntity<?> review(@PathVariable Long id, @RequestParam Map<String, String> model, @AuthenticationPrincipal CustomUserDetails user) {
        Book book = books.get(id);

        String content = model.get("content");
        try {
            int rating = Integer.parseInt(model.get("rating"));

            reviews.put(new Review(user.getUser(), book, content, rating, LocalDateTime.now()));
            return ResponseEntity.noContent().build();
        } catch (NumberFormatException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}")
    public String bookDetails(@PathVariable Long id, Model model) {
        if (!books.containsKey(id)) {
            return "error/404";
        }

        PageController.BookDto book = books.get(id).toBookDto();
        model.addAttribute("pageTitle", book.getTitle() + " - Bookshelf");
        model.addAttribute("book", book);

        model.addAttribute("reviews", getReviewsForBook(id));

        return "book/book-details";
    }

    @PostMapping("/add")
    public String addBook(
            @RequestParam Map<String, String> model,
            RedirectAttributes redirectAttributes
    ) {
        String image = model.get("coverImage");
        books.put(new Book(model.get("title"), model.get("author"), model.get("description"), image, model.get("genres")));
//        System.out.println("aaa");
//        System.out.println(model);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Книга успешно добавлена"
        );

        return "redirect:/";
    }

    private List<Review> getReviewsForBook(Long bookId) {
        Book book = books.get(bookId);
        List<Review> reviews = book.getReviews();
        return reviews;
    }

    @GetMapping("/add")
    public String addBookPage(Model model) {
        model.addAttribute("pageTitle", "Добавить книгу - Bookshelf");
        return "book/add-book";
    }
}
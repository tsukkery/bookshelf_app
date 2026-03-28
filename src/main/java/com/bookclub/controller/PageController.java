package com.bookclub.controller;

import com.bookclub.CustomUserDetails;
import com.bookclub.entity.Book;
import com.bookclub.entity.BookList;
import com.bookclub.entity.BookListEntry;
import com.bookclub.entity.User;
import com.bookclub.service.BookService;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.*;

@Controller
@AllArgsConstructor
public class PageController {

    private final BookService books;

    @GetMapping("/")
    public String home(Model model, @RequestParam(required = false) String search, @AuthenticationPrincipal CustomUserDetails user) {
        model.addAttribute("pageTitle", "Каталог книг - Bookshelf");
        model.addAttribute("searchQuery", search);

        List<BookDto> allBooks = new ArrayList<>();
        for (Book book : books.all()) {
            allBooks.add(book.toBookDto());
        }
//        List<BookDto> mockBooks = Arrays.asList(
//                new BookDto(1L, "1984", "Джордж Оруэлл", 4.5, 128, null),
//                new BookDto(2L, "Мастер и Маргарита", "Михаил Булгаков", 4.8, 256, null),
//                new BookDto(3L, "Преступление и наказание", "Фёдор Достоевский", 4.3, 189, null),
//                new BookDto(4L, "Гарри Поттер и философский камень", "Дж. К. Роулинг", 4.7, 312, null),
//                new BookDto(5L, "Маленький принц", "Антуан де Сент-Экзюпери", 4.9, 96, null),
//                new BookDto(6L, "Война и мир", "Лев Толстой", 4.2, 421, null)
//        );

        if (search != null && !search.isEmpty()) {
            String searchLower = search.toLowerCase();
            allBooks = allBooks.stream()
                    .filter(book -> book.getTitle().toLowerCase().contains(searchLower) ||
                            book.getAuthor().toLowerCase().contains(searchLower))
                    .toList();
        }

        if (user != null) {
            model.addAttribute("readingLists", user.getUser().getLists());
            model.addAttribute("books", allBooks.stream().map(b -> {
                Map<String, Object> map = new HashMap<>();

                map.put("id", b.id);
                map.put("title", b.title);
                map.put("author", b.author);
                map.put("description", b.description);
                map.put("averageRating", b.averageRating);
                map.put("reviewCount", b.reviewCount);
                map.put("coverImage", b.coverImage);
                map.put("genres", b.genres);
                map.put("currentList", currentList(user.getUser(), b));

                return map;
            }).toList());
        } else {
            model.addAttribute("books", allBooks);
        }
        return "index";
    }

    private long currentList(User user, BookDto b) {
        for (BookList list : user.getLists()) {
            for (BookListEntry entry : list.getEntries()) {
                if (Objects.equals(entry.getBook().getId(), b.getId())) return list.getId();
            }
        }
        return -1;
    }

    @Getter
    public static class BookDto {
        private Long id;
        private String title;
        private String author;
        private String description;
        private double averageRating;
        private int reviewCount;
        private String coverImage;
        private String genres;

        public BookDto(Long id, String title, String author, String description, double averageRating, int reviewCount, String coverImage, String genres) {
            this.id = id;
            this.title = title;
            this.author = author;
            this.description = description;
            this.averageRating = averageRating;
            this.reviewCount = reviewCount;
            this.coverImage = coverImage;
            this.genres = genres;
        }
    }
}
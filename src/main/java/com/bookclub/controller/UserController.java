package com.bookclub.controller;

import com.bookclub.CustomUserDetails;
import com.bookclub.entity.BookList;
import com.bookclub.entity.BookListEntry;
import com.bookclub.entity.User;
import com.bookclub.service.BookListService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.*;

@Controller
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final BookListService bookLists;

    @GetMapping("/profile")
    public String profile(Model model, @AuthenticationPrincipal CustomUserDetails userDetails) {
        model.addAttribute("pageTitle", "Мой профиль - Bookshelf");

        User user = userDetails.getUser();
        Map<String, Object> userData = new HashMap<>();
        userData.put("username", user.getUsername());
        userData.put("registrationDate", user.getRegistrationDate()
                .format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
//        userData.put("booksRead", 12);
//        userData.put("followers", 3);
        userData.put("reviewsCount", user.getReviews().size());
        userData.put("avatar", "/images/default-avatar.png");

        model.addAttribute("user", userData);

        List<Map<String, Object>> readingLists = new ArrayList<>();
        for (BookList list : user.getLists()) {
            var items = new ArrayList<Map<String, Object>>();
            for (BookListEntry entry : list.getEntries()) {
                items.add(createBookItem(entry.getBook().getTitle(), entry.getBook().getAuthor(), entry.getBook().getId(), list.getId()));
            }
            readingLists.add(createReadingList(list.getName(), list.getEntries().size(), items, list.getId()));
        }

        model.addAttribute("readingLists", readingLists);

        return "user/profile";
    }

    @PostMapping("/profile/add-list")
    @ResponseBody
    @Transactional
    public void addList(Model model, @AuthenticationPrincipal CustomUserDetails userDetails) {
        User user = userDetails.getUser();
        bookLists.put(new BookList(user, "Новый список"));
    }

    @PostMapping("/profile/delete-list")
    @ResponseBody
    public ResponseEntity<Void> deleteList(@RequestBody Map<String, Long> data) {
        Long id = data.get("id");
        bookLists.remove(id);
        bookLists.flush();
        return ResponseEntity.ok().build();
    }

    @PostMapping("/profile/rename-list")
    @ResponseBody
    public ResponseEntity<Void> renameList(@RequestBody Map<String, String> data) {
        Long id = Long.parseLong(data.get("id"));
        String name = data.get("name");

        bookLists.renameList(id, name);

        return ResponseEntity.ok().build();
    }

    @GetMapping("/settings")
    public String settings(Model model) {
        model.addAttribute("pageTitle", "Настройки аккаунта - Bookshelf");
        return "user/settings";
    }

    /*@GetMapping("/groups")
    public String groups(Model model) {
        model.addAttribute("pageTitle", "Мои группы - Bookshelf");

        List<Map<String, Object>> groups = Arrays.asList(
                createGroup("Литературный кружок Москва", 8),
                createGroup("Литературный кружок не Москва", 15)
        );

        model.addAttribute("groups", groups);

        return "group/groups";
    }*/

    private Map<String, Object> createReadingList(String name, int count, List<Map<String, Object>> books, long id) {
        Map<String, Object> list = new HashMap<>();
        list.put("name", name);
        list.put("count", count);
        list.put("books", books);
        list.put("expanded", name.equals("Читаю"));
        list.put("id", id);
        return list;
    }

    private Map<String, Object> createBookItem(String title, String author, long id, long currentList) {
        Map<String, Object> book = new HashMap<>();
        book.put("title", title);
        book.put("author", author);
        book.put("id", id);
        book.put("currentList", currentList);
        return book;
    }

    private Map<String, Object> createGroup(String name, int members) {
        Map<String, Object> group = new HashMap<>();
        group.put("name", name);
        group.put("members", members);
        group.put("id", UUID.randomUUID().toString().substring(0, 8));
        return group;
    }
}

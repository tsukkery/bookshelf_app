package com.bookclub.controller;

import com.bookclub.WebSecurityConfig;
import com.bookclub.entity.Book;
import com.bookclub.entity.BookList;
import com.bookclub.entity.User;
import com.bookclub.service.BookListService;
import com.bookclub.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService users;
    private final BookListService bookLists;

    @GetMapping("/login")
    public String loginPage(Model model) {
        model.addAttribute("pageTitle", "Вход в аккаунт - Bookshelf");
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("pageTitle", "Регистрация - Bookshelf");
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@RequestParam Map<String, String> model) {
        System.out.println(model);

        String username = model.get("username");
        String email = model.get("email");
        String password = model.get("password");

        User user = users.put(new User(username, email, WebSecurityConfig.encoder.encode(password)));
        bookLists.put(new BookList(user, "В планах"));
        bookLists.put(new BookList(user, "Читаю"));
        bookLists.put(new BookList(user, "Прочитано"));
        bookLists.put(new BookList(user, "Брошено"));
        return "redirect:/login";
    }
}
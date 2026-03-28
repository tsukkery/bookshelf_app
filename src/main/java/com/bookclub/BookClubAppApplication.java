package com.bookclub;

import com.bookclub.entity.Book;
import com.bookclub.entity.Review;
import com.bookclub.entity.User;
import com.bookclub.service.BookService;
import com.bookclub.service.ReviewService;
import com.bookclub.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

@SpringBootApplication
@AllArgsConstructor
public class BookClubAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(BookClubAppApplication.class, args);
    }

    private final BookService books;
    private final ReviewService reviews;
    private final UserService users;

    @EventListener(ApplicationReadyEvent.class)
    public void doSomethingAfterStartup() {
        if (books.count() > 0) return;
//        book1.put("id", 1L);
//        book1.put("title", "1984");
//        book1.put("author", "Джордж Оруэлл");
//        book1.put("genres", );
//        book1.put("description", );
//        book1.put("coverImage", null);
//        book1.put("averageRating", 4.5);
//        book1.put("ratingCount", 128);
        Book book1 = new Book("1984", "Джордж Оруэлл", "Роман-антиутопия Джорджа Оруэлла, изданный в 1949 году. " +
                "Роман рассказывает о жизни вымышленного тоталитарного общества, управляемого Партией. " +
                "Повествование ведётся от лица Уинстона Смита, сотрудника Министерства правды, " +
                "который постепенно приходит к осознанию своего несогласия с режимом.", "Антиутопия, Политический роман, Научная фантастика");
//        book2.put("id", 2L);
//        book2.put("title", );
//        book2.put("author", );
//        book2.put("genres", );
//        book2.put("description", );
//        book2.put("coverImage", null);
//        book2.put("averageRating", 4.8);
//        book2.put("ratingCount", 256);
        Book book2 = new Book("Мастер и Маргарита", "Михаил Булгаков", "Роман Михаила Булгакова, работа над которым началась в конце 1920-х годов " +
                "и продолжалась вплоть до смерти писателя. Одна из самых загадочных и увлекательных книг " +
                "в мировой литературе XX века, сочетающая в себе элементы мистики, сатиры и философской притчи.", "Роман, Фантастика, Мистика, Сатира");
//        book3.put("id", 3L);
//        book3.put("title", );
//        book3.put("author", );
//        book3.put("genres", );
//        book3.put("description", );
//        book3.put("coverImage", null);
//        book3.put("averageRating", 4.7);
//        book3.put("ratingCount", 189);
        Book book3 = new Book("Преступление и наказание", "Фёдор Достоевский", "Роман Фёдора Михайловича Достоевского, впервые опубликованный в 1866 году. " +
                "История бывшего студента Родиона Раскольникова, совершившего убийство и пытающегося " +
                "оправдать его своей теорией о \"праве сильной личности\".", "Роман, Психологическая драма, Философия");
        book1 = books.put(book1);
        book2 = books.put(book2);
        book3 = books.put(book3);

        User user1 = users.put(new User("Мария Иванова", "mashka8004575@mail.ru", "pa$$w0rd"));
        User user2 = users.put(new User("Алексей Петров", "aleksei.p@mail.ru", "pa$$w0rd"));
        User user3 = users.put(new User("Сергей Волков", "serejenka2008@mail.ru", "pa$$w0rd"));
        User user4 = users.put(new User("Ольга Новикова", "novikova.o@mail.ru", "pa$$w0rd"));
        User user5 = users.put(new User("Дмитрий Соколов", "9165738891@mail.ru", "pa$$w0rd"));
        User user6 = users.put(new User("Анна Ковалёва", "a.kovaleva@mail.ru", "pa$$w0rd"));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");

        reviews.put(new Review(user1, book1, "Невероятно сильная книга! Актуальность не теряется с годами.", 5, LocalDate.parse("15.01.2024", formatter).atStartOfDay()));
        reviews.put(new Review(user2, book1, "Отличная антиутопия.", 4, LocalDate.parse("20.02.2024", formatter).atStartOfDay()));
        reviews.put(new Review(user3, book2, "Гениальное произведение!", 5, LocalDate.parse("10.03.2024", formatter).atStartOfDay()));
        reviews.put(new Review(user4, book2, "Перечитываю каждый год. Каждый раз открываю что-то новое.", 5, LocalDate.parse("25.03.2024", formatter).atStartOfDay()));
        reviews.put(new Review(user5, book3, "Величайший роман о человеческой душе.", 5, LocalDate.parse("05.04.2024", formatter).atStartOfDay()));
        reviews.put(new Review(user6, book3, "Сложно читать.", 4, LocalDate.parse("12.04.2024", formatter).atStartOfDay()));
    }

}
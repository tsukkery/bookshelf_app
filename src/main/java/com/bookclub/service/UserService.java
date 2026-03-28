package com.bookclub.service;

import com.bookclub.entity.Book;
import com.bookclub.entity.User;
import com.bookclub.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class UserService {

    private final UserRepository repository;

    @Transactional
    public User put(User user) {
        return repository.saveAndFlush(user);
    }

    public long count() {
        return repository.count();
    }

    public User get(Long id) {
        return repository.findById(id).orElse(null);
    }

    public boolean containsKey(Long id) {
        return repository.existsById(id);
    }

    public Iterable<User> all() {
        return repository.findAll();
    }
}

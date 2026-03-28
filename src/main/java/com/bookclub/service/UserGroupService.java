package com.bookclub.service;

import com.bookclub.entity.GroupMembership;
import com.bookclub.entity.UserGroup;
import com.bookclub.repository.GroupMembershipRepository;
import com.bookclub.repository.UserGroupRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class UserGroupService {
    private final UserGroupRepository repository;

    @Transactional
    public UserGroup put(UserGroup book) {
        return repository.saveAndFlush(book);
    }

    public long count() {
        return repository.count();
    }

    public UserGroup get(Long id) {
        return repository.findById(id).orElse(null);
    }

    public boolean containsKey(Long id) {
        return repository.existsById(id);
    }

    public Iterable<UserGroup> all() {
        return repository.findAll();
    }
}

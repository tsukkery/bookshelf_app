package com.bookclub.service;

import com.bookclub.entity.GroupMembership;
import com.bookclub.entity.Review;
import com.bookclub.repository.GroupMembershipRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class GroupMembershipService {
    private final GroupMembershipRepository repository;

    @Transactional
    public void put(GroupMembership book) {
        repository.saveAndFlush(book);
    }

    public long count() {
        return repository.count();
    }

    public GroupMembership get(Long id) {
        return repository.findById(id).orElse(null);
    }

    public boolean containsKey(Long id) {
        return repository.existsById(id);
    }

    public Iterable<GroupMembership> all() {
        return repository.findAll();
    }
}

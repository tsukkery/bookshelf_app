package com.bookclub.service;

import com.bookclub.entity.GroupMembership;
import com.bookclub.entity.GroupMessage;
import com.bookclub.repository.GroupMembershipRepository;
import com.bookclub.repository.GroupMessageRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class GroupMessageService {
    private final GroupMessageRepository repository;

    @Transactional
    public void put(GroupMessage book) {
        repository.saveAndFlush(book);
    }

    public long count() {
        return repository.count();
    }

    public GroupMessage get(Long id) {
        return repository.findById(id).orElse(null);
    }

    public boolean containsKey(Long id) {
        return repository.existsById(id);
    }

    public Iterable<GroupMessage> all() {
        return repository.findAll();
    }
}

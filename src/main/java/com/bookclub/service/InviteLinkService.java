package com.bookclub.service;

import com.bookclub.entity.GroupMembership;
import com.bookclub.entity.User;
import com.bookclub.entity.UserGroup;
import com.bookclub.repository.UserGroupRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@AllArgsConstructor
public class InviteLinkService {

    private final Map<Long, String> tempTokens = new ConcurrentHashMap<>();
    private final Map<String, Long> groupLookup = new ConcurrentHashMap<>();

    private final UserGroupRepository groupRepository;
    private final GroupMembershipService groupMemberships;

    public String generateInviteLink(Long groupId) {
        UserGroup group = groupRepository.findById(groupId)
                .orElseThrow();

        if (getInviteToken(group) == null) {
            setInviteToken(group, UUID.randomUUID().toString());
        }

        return "http://localhost:8080/join?token=" + getInviteToken(group);
    }

    private void setInviteToken(UserGroup group, String string) {
        tempTokens.put(group.getId(), string);
        groupLookup.put(string, group.getId());
    }

    private UserGroup getGroup(String token) {
        return groupRepository.findById(groupLookup.get(token)).orElse(null);
    }

    private String getInviteToken(UserGroup group) {
        return tempTokens.get(group.getId());
    }

    public void joinByToken(String token, User user) {
        UserGroup group = getGroup(token);
        for (GroupMembership groupMembership : groupMemberships.all()) {
            if (groupMembership.getGroup().getId().equals(group.getId()) && groupMembership.getUser().getId().equals(user.getId())) return;
        }
        groupMemberships.put(new GroupMembership(group, user, GroupMembership.Role.MEMBER));
    }
}

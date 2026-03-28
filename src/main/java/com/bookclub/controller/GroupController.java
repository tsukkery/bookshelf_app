package com.bookclub.controller;

import com.bookclub.CustomUserDetails;
import com.bookclub.entity.GroupMembership;
import com.bookclub.entity.GroupMessage;
import com.bookclub.entity.User;
import com.bookclub.entity.UserGroup;
import com.bookclub.service.GroupMembershipService;
import com.bookclub.service.GroupMessageService;
import com.bookclub.service.InviteLinkService;
import com.bookclub.service.UserGroupService;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/user/groups")
@RequiredArgsConstructor
public class GroupController {

    private final GroupMembershipService groupsMemberships;
    private final UserGroupService userGroups;
    private final GroupMessageService groupMessages;
    private final InviteLinkService inviteLinks;

    @GetMapping
    public String getGroupsPage(
            @RequestParam(required = false) Long groupId,
            Model model, @AuthenticationPrincipal CustomUserDetails userDetails) {

        User user = userDetails.getUser();

        List<GroupDto> groups = new ArrayList<>();
        Map<Long, List<MessageDto>> chats = new HashMap<>();
        for (GroupMembership groupMembership : groupsMemberships.all()) {
            if (groupMembership.getUser().getId().equals(user.getId())) {
                UserGroup group = groupMembership.getGroup();
                groups.add(new GroupDto(group.getId(), group.getName(), group.getMemberships().size(), "#4361ee", "fas fa-rocket"));
                chats.put(group.getId(), new ArrayList<>());
            }
        }
//        List<GroupDto> groups = List.of(
//                new GroupDto(1L, "Фантасты XXI", 12, "#4361ee", "fas fa-rocket"),
//                new GroupDto(2L, "Нон-фикшн клуб", 8, "#2a9d8f", "fas fa-flask"),
//                new GroupDto(3L, "Классика у камина", 15, "#9c89b8", "fas fa-crown")
//        );

        Map<Long, List<BookDto>> books = Map.of(
                1L, List.of(new BookDto("Гиперион"), new BookDto("Дюна")),
                2L, List.of(new BookDto("Sapiens")),
                3L, List.of(new BookDto("Анна Каренина"))
        );

        for (GroupMessage groupMessage : groupMessages.all()) {
            UserGroup group = groupMessage.getGroup();
            List<MessageDto> messages = chats.get(group.getId());
            if (messages != null) messages.add(new MessageDto(groupMessage.getUser().getUsername(), groupMessage.getText()));
        }
//        Map<Long, List<MessageDto>> chats = Map.of(
//                1L, List.of(new MessageDto("Анна", "Как вам книга?")),
//                2L, List.of(new MessageDto("Мария", "Очень круто")),
//                3L, List.of(new MessageDto("Иван", "Классика зашла"))
//        );

        // выбор группы
        Long selectedId = (groupId != null) ? groupId : null;

        GroupDto selectedGroup = groups.stream()
                .filter(g -> g.getId().equals(selectedId))
                .findFirst()
                .orElse(null);

        model.addAttribute("groups", groups);
        model.addAttribute("selectedGroup", selectedGroup);
        model.addAttribute("books", books);
        model.addAttribute("chats", chats);
        model.addAttribute("user", Map.of(
                "username", user.getUsername()
        ));

        return "group/groups";
    }

    @GetMapping("/{groupId}/messages")
    @ResponseBody
    public List<MessageDto> getMessages(@PathVariable Long groupId, @AuthenticationPrincipal CustomUserDetails userDetails) {
        User user = userDetails.getUser();
        UserGroup group = userGroups.get(groupId);

        boolean valid = false;
        for (GroupMembership groupMembership : groupsMemberships.all()) {
            if (!groupMembership.getGroup().getId().equals(group.getId())) continue;
            if (groupMembership.getUser().getId().equals(user.getId())) {
                valid = true;
                break;
            }
        }
        if (!valid) return List.of();

        List<MessageDto> messages = new ArrayList<>();
        for (GroupMessage groupMessage : groupMessages.all()) {
            if (!groupMessage.getGroup().getId().equals(groupId)) continue;
            messages.add(new MessageDto(groupMessage.getUser().getUsername(), groupMessage.getText()));
        }
        return messages;
    }

    @PostMapping("/rename")
    public ResponseEntity<Void> renameGroup(@RequestBody RenameGroupRequest request, @AuthenticationPrincipal CustomUserDetails userDetails) {
        User user = userDetails.getUser();
        UserGroup group = userGroups.get(request.groupId);

        group.setName(request.name);
        boolean valid = false;
        for (GroupMembership groupMembership : groupsMemberships.all()) {
            if (!groupMembership.getGroup().getId().equals(group.getId())) continue;
            if (groupMembership.getUser().getId().equals(user.getId()) &&
                    (groupMembership.getRole() == GroupMembership.Role.MODERATOR || groupMembership.getRole() == GroupMembership.Role.ADMIN)) {
                valid = true;
                break;
            }
        }
        if (!valid) return ResponseEntity.badRequest().build();
        userGroups.put(group);

        return ResponseEntity.ok().build();
    }

    @Data
    public static class RenameGroupRequest {
        private Long groupId;
        private String name;
    }

    @GetMapping("{id}/invite-link")
    public ResponseEntity<String> getInviteLink(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails userDetails) {
        User user = userDetails.getUser();
        UserGroup group = userGroups.get(id);

        boolean valid = false;
        for (GroupMembership groupMembership : groupsMemberships.all()) {
            if (!groupMembership.getGroup().getId().equals(group.getId())) continue;
            if (groupMembership.getUser().getId().equals(user.getId())) {
                valid = true;
                break;
            }
        }
        if (!valid) return ResponseEntity.ok("INVALID");

        String link = inviteLinks.generateInviteLink(id);
        return ResponseEntity.ok(link);
    }

    @PostMapping("new")
    @ResponseBody
    @Transactional
    public void createGroup(Model model, @AuthenticationPrincipal CustomUserDetails userDetails) {
        User user = userDetails.getUser();
        UserGroup g = userGroups.put(new UserGroup("Новый кружок", "Описание группы", user));
        groupsMemberships.put(new GroupMembership(g, user, GroupMembership.Role.ADMIN));
    }

    @PostMapping()
    @ResponseBody
    @Transactional
    public void sendMessage(Model model, @RequestBody TextRequest request, @AuthenticationPrincipal CustomUserDetails userDetails) {
        User user = userDetails.getUser();

        boolean valid = false;
        for (GroupMembership groupMembership : groupsMemberships.all()) {
            if (groupMembership.getUser().getId().equals(user.getId()) && groupMembership.getGroup().getId().equals(request.groupId)) {
                valid = true;
                break;
            }
        }
        if (!valid) return;
        groupMessages.put(new GroupMessage(userGroups.get(request.getGroupId()), user, request.getText()));
    }

    @Data
    public static class TextRequest {
        private String text;
        private Long groupId;
    }

    @Data
    @AllArgsConstructor
    public static class GroupDto {
        private Long id;
        private String name;
        private int members;
        private String color;
        private String icon;
    }

    @Data
    @AllArgsConstructor
    public static class BookDto {
        private String title;
    }

    @Data
    @AllArgsConstructor
    public static class MessageDto {
        private String author;
        private String text;
    }
}

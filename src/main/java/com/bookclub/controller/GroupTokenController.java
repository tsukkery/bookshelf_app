package com.bookclub.controller;

import com.bookclub.CustomUserDetails;
import com.bookclub.entity.User;
import com.bookclub.service.InviteLinkService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping
@RequiredArgsConstructor
public class GroupTokenController {

    private final InviteLinkService inviteLinkService;

    @GetMapping("/join")
    public String joinByToken(
            @RequestParam String token,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            RedirectAttributes redirectAttributes
    ) {
        if (userDetails == null) {
            return "redirect:/login";
        }
        User user = userDetails.getUser();

        try {
            inviteLinkService.joinByToken(token, user);
            redirectAttributes.addFlashAttribute("success", "Вы присоединились к группе");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Неверная ссылка приглашения");
        }

        return "redirect:/user/groups";
    }
}

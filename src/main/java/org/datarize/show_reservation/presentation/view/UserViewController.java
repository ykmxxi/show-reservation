package org.datarize.show_reservation.presentation.view;

import java.time.LocalDate;

import org.datarize.show_reservation.application.UserService;
import org.datarize.show_reservation.application.request.RegisterUserRequest;
import org.datarize.show_reservation.domain.User;
import org.datarize.show_reservation.domain.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserViewController {

    private final UserService userService;
    private final UserRepository userRepository;

    @GetMapping("/register")
    public String registerForm() {
        return "user/register";
    }

    @PostMapping("/register")
    public String register(
            @RequestParam String userId,
            @RequestParam String name,
            @RequestParam LocalDate birthDate,
            RedirectAttributes redirectAttributes
    ) {
        try {
            RegisterUserRequest request = new RegisterUserRequest(userId, name, birthDate);
            userService.registerUser(request);
            redirectAttributes.addFlashAttribute("success", "회원가입이 완료되었습니다. 로그인해주세요.");
            return "redirect:/user/login";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/user/register";
        }
    }

    @GetMapping("/login")
    public String loginForm() {
        return "user/login";
    }

    @PostMapping("/login")
    public String login(
            @RequestParam String userId,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        return userRepository.findByUserId(userId)
                .map(user -> {
                    session.setAttribute("userId", user.getUserId());
                    session.setAttribute("userName", user.getName());
                    session.setAttribute("userInternalId", user.getId());
                    return "redirect:/";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "존재하지 않는 사용자입니다.");
                    return "redirect:/user/login";
                });
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}

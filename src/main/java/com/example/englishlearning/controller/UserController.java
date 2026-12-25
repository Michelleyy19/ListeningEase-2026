package com.example.englishlearning.controller;

import com.example.englishlearning.entity.User;
import com.example.englishlearning.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String redirect, Model model) {
        model.addAttribute("redirect", redirect == null ? "" : redirect);
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        @RequestParam(required = false) String redirect,
                        HttpSession session,
                        Model model) {
        User user = userService.login(username, password);
        if (user == null) {
            model.addAttribute("error", "用户名或密码不正确");
            model.addAttribute("redirect", redirect == null ? "" : redirect);
            return "login";
        }
        session.setAttribute("loginUser", user);
        if (redirect != null && (redirect.startsWith("/admin") || redirect.startsWith("/wordbook") || redirect.startsWith("/comment"))) {
            return "redirect:" + redirect;
        }
        return "redirect:/";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String username,
                           @RequestParam String password,
                           @RequestParam(required = false) String email,
                           HttpSession session,
                           Model model) {
        String error = userService.register(username, password, email);
        if (error != null) {
            model.addAttribute("error", error);
            return "register";
        }
        User user = userService.login(username, password);
        session.setAttribute("loginUser", user);
        return "redirect:/";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}

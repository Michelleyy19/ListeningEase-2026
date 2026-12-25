package com.example.englishlearning.controller;

import com.example.englishlearning.entity.User;
import com.example.englishlearning.service.CommentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping("/comment/add")
    public String add(@RequestParam Long lessonId,
                      @RequestParam String content,
                      HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        if (content != null && !content.isBlank()) {
            commentService.addComment(lessonId, user.getId(), content);
        }
        return "redirect:/lesson/" + lessonId;
    }

    @PostMapping("/comment/delete/{id}")
    public String delete(@PathVariable Long id, @RequestParam Long lessonId, HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        if (user != null && "admin".equals(user.getRole())) {
            commentService.deleteById(id);
        }
        return "redirect:/lesson/" + lessonId;
    }
}

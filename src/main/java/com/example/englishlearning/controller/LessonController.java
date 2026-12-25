package com.example.englishlearning.controller;

import com.example.englishlearning.entity.Comment;
import com.example.englishlearning.entity.Lesson;
import com.example.englishlearning.entity.Sentence;
import com.example.englishlearning.service.LessonService;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class LessonController {

    private final LessonService lessonService;

    public LessonController(LessonService lessonService) {
        this.lessonService = lessonService;
    }

    @GetMapping("/lesson/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Lesson lesson = lessonService.getById(id);
        if (lesson == null) {
            return "redirect:/";
        }
        lessonService.increaseViewCount(id);
        List<Sentence> sentences = lessonService.listSentences(id);
        List<Comment> comments = lessonService.listComments(id);
        model.addAttribute("lesson", lesson);
        model.addAttribute("sentences", sentences);
        model.addAttribute("comments", comments);
        return "lesson";
    }
}

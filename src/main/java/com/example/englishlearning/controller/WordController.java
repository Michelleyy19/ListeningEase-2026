package com.example.englishlearning.controller;

import com.example.englishlearning.entity.User;
import com.example.englishlearning.entity.Word;
import com.example.englishlearning.service.WordService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class WordController {

    private final WordService wordService;

    public WordController(WordService wordService) {
        this.wordService = wordService;
    }

    @GetMapping("/wordbook")
    public String wordbook(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loginUser");
        model.addAttribute("words", wordService.listWordbook(user.getId()));
        return "wordbook";
    }

    @PostMapping("/word/add")
    @ResponseBody
    public String add(@RequestParam Long sentenceId,
                      @RequestParam String word,
                      @RequestParam(required = false) String phonetic,
                      @RequestParam(required = false) String meaning,
                      HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        String error = wordService.addWord(user.getId(), sentenceId, word, phonetic, meaning);
        return error == null ? "ok" : error;
    }

    @PostMapping("/word/delete/{id}")
    public String delete(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        wordService.deleteById(id, user.getId());
        return "redirect:/wordbook";
    }
}

package com.example.englishlearning.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.englishlearning.entity.Category;
import com.example.englishlearning.entity.Comment;
import com.example.englishlearning.entity.Lesson;
import com.example.englishlearning.entity.Sentence;
import com.example.englishlearning.entity.User;
import com.example.englishlearning.mapper.CategoryMapper;
import com.example.englishlearning.mapper.SentenceMapper;
import com.example.englishlearning.service.CommentService;
import com.example.englishlearning.service.LessonService;
import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final LessonService lessonService;
    private final CommentService commentService;
    private final CategoryMapper categoryMapper;
    private final SentenceMapper sentenceMapper;

    public AdminController(LessonService lessonService, CommentService commentService,
                           CategoryMapper categoryMapper, SentenceMapper sentenceMapper) {
        this.lessonService = lessonService;
        this.commentService = commentService;
        this.categoryMapper = categoryMapper;
        this.sentenceMapper = sentenceMapper;
    }

    @GetMapping("/lessons")
    public String lessons(Model model) {
        model.addAttribute("lessons", lessonService.listWithMeta());
        return "admin/lessons";
    }

    @GetMapping("/lesson/new")
    public String newLesson(Model model) {
        model.addAttribute("categories", categoryMapper.selectList(null));
        model.addAttribute("lesson", new Lesson());
        return "admin/lesson-edit";
    }

    @GetMapping("/lesson/edit/{id}")
    public String editLesson(@PathVariable Long id, Model model) {
        Lesson lesson = lessonService.getById(id);
        if (lesson == null) {
            return "redirect:/admin/lessons";
        }
        StringBuilder sb = new StringBuilder();
        for (Sentence s : lessonService.listSentences(id)) {
            sb.append(s.getEnText()).append(" | ")
                    .append(s.getCnText() == null ? "" : s.getCnText()).append(" | ")
                    .append(s.getTip() == null ? "" : s.getTip()).append("\n");
        }
        model.addAttribute("lesson", lesson);
        model.addAttribute("sentenceText", sb.toString());
        model.addAttribute("categories", categoryMapper.selectList(null));
        return "admin/lesson-edit";
    }

    @PostMapping("/lesson/save")
    public String saveLesson(@RequestParam(required = false) Long id,
                             @RequestParam String title,
                             @RequestParam(required = false) String subtitle,
                             @RequestParam String level,
                             @RequestParam Long categoryId,
                             @RequestParam(required = false) String introCn,
                             @RequestParam(required = false) String coverColor,
                             @RequestParam(required = false) String sentences,
                             HttpSession session) {
        User admin = (User) session.getAttribute("loginUser");
        Lesson lesson = new Lesson();
        lesson.setTitle(title.trim());
        lesson.setSubtitle(subtitle == null ? "" : subtitle.trim());
        lesson.setLevel(level);
        lesson.setCategoryId(categoryId);
        lesson.setAuthorId(admin.getId());
        lesson.setIntroCn(introCn == null ? "" : introCn.trim());
        lesson.setCoverColor(coverColor == null || coverColor.isBlank() ? "#2f6f6d" : coverColor.trim());
        List<Sentence> parsed = parseSentences(sentences);

        if (id != null) {
            Lesson old = lessonService.getById(id);
            if (old != null) {
                lesson.setId(id);
                lesson.setCreateTime(old.getCreateTime());
                lesson.setViewCount(old.getViewCount());
                sentenceMapper.delete(new LambdaQueryWrapper<Sentence>().eq(Sentence::getLessonId, id));
                lessonService.saveLesson(lesson, parsed);
            }
        } else {
            lessonService.saveLesson(lesson, parsed);
        }
        return "redirect:/admin/lessons";
    }

    @PostMapping("/lesson/delete/{id}")
    public String deleteLesson(@PathVariable Long id) {
        lessonService.deleteLesson(id);
        return "redirect:/admin/lessons";
    }

    @GetMapping("/comments")
    public String comments(Model model) {
        List<Comment> all = new ArrayList<>();
        for (Lesson lesson : lessonService.listWithMeta()) {
            all.addAll(commentService.listByLesson(lesson.getId()));
        }
        model.addAttribute("comments", all);
        return "admin/comments";
    }

    @PostMapping("/comment/delete/{id}")
    public String deleteComment(@PathVariable Long id) {
        commentService.deleteById(id);
        return "redirect:/admin/comments";
    }

    /** 解析逐句文本：每行格式为「英文原句 | 中文翻译 | 学习提示」 */
    private List<Sentence> parseSentences(String text) {
        List<Sentence> result = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return result;
        }
        for (String line : text.split("\\r?\\n")) {
            if (line.isBlank()) {
                continue;
            }
            String[] parts = line.split("\\|", -1);
            Sentence s = new Sentence();
            s.setEnText(parts[0].trim());
            s.setCnText(parts.length > 1 ? parts[1].trim() : "");
            s.setTip(parts.length > 2 ? parts[2].trim() : "");
            result.add(s);
        }
        return result;
    }
}

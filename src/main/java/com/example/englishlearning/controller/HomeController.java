package com.example.englishlearning.controller;

import com.example.englishlearning.entity.Category;
import com.example.englishlearning.entity.Lesson;
import com.example.englishlearning.entity.Sentence;
import com.example.englishlearning.mapper.CategoryMapper;
import com.example.englishlearning.service.LessonService;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

    private final LessonService lessonService;
    private final CategoryMapper categoryMapper;

    public HomeController(LessonService lessonService, CategoryMapper categoryMapper) {
        this.lessonService = lessonService;
        this.categoryMapper = categoryMapper;
    }

    @GetMapping("/")
    public String index(@RequestParam(required = false) Long categoryId,
                        @RequestParam(required = false) String keyword,
                        Model model) {
        List<Category> categories = categoryMapper.selectList(null);
        List<Lesson> all = lessonService.listWithMeta();
        List<Lesson> lessons = new ArrayList<>();
        for (Lesson lesson : all) {
            if (categoryId != null && !categoryId.equals(lesson.getCategoryId())) {
                continue;
            }
            if (keyword != null && !keyword.isBlank()) {
                String kw = keyword.trim().toLowerCase(Locale.ROOT);
                String haystack = (lesson.getTitle() + " " + lesson.getSubtitle() + " " + lesson.getIntroCn())
                        .toLowerCase(Locale.ROOT);
                if (!haystack.contains(kw)) {
                    continue;
                }
            }
            lessons.add(lesson);
        }
        model.addAttribute("categories", categories);
        model.addAttribute("lessons", lessons);
        model.addAttribute("currentCategoryId", categoryId);
        model.addAttribute("keyword", keyword);
        model.addAttribute("dailySentence", pickDailySentence());
        return "index";
    }

    /** 首页“每日一句”：取自听力材料库中的真实句子 */
    private Sentence pickDailySentence() {
        List<Sentence> sentences = lessonService.listSentences(1L);
        if (sentences != null && !sentences.isEmpty()) {
            int index = Math.abs(java.time.LocalDate.now().getDayOfYear()) % sentences.size();
            return sentences.get(index);
        }
        return null;
    }
}

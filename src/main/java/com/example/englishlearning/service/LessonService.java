package com.example.englishlearning.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.englishlearning.entity.Comment;
import com.example.englishlearning.entity.Lesson;
import com.example.englishlearning.entity.Sentence;
import com.example.englishlearning.entity.Word;
import com.example.englishlearning.mapper.CommentMapper;
import com.example.englishlearning.mapper.LessonMapper;
import com.example.englishlearning.mapper.SentenceMapper;
import com.example.englishlearning.mapper.WordMapper;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LessonService {

    private final LessonMapper lessonMapper;
    private final SentenceMapper sentenceMapper;
    private final CommentMapper commentMapper;
    private final WordMapper wordMapper;

    public LessonService(LessonMapper lessonMapper, SentenceMapper sentenceMapper,
                         CommentMapper commentMapper, WordMapper wordMapper) {
        this.lessonMapper = lessonMapper;
        this.sentenceMapper = sentenceMapper;
        this.commentMapper = commentMapper;
        this.wordMapper = wordMapper;
    }

    public List<Lesson> listWithMeta() {
        return lessonMapper.selectLessonsWithMeta();
    }

    public Lesson getById(Long id) {
        return lessonMapper.selectLessonWithMeta(id);
    }

    public List<Sentence> listSentences(Long lessonId) {
        return sentenceMapper.selectByLessonId(lessonId);
    }

    public List<Comment> listComments(Long lessonId) {
        return commentMapper.selectByLessonId(lessonId);
    }

    public void increaseViewCount(Long lessonId) {
        Lesson lesson = lessonMapper.selectById(lessonId);
        if (lesson != null) {
            lesson.setViewCount((lesson.getViewCount() == null ? 0 : lesson.getViewCount()) + 1);
            lessonMapper.updateById(lesson);
        }
    }

    /** 新增听力材料及其逐句文本 */
    @Transactional
    public Long saveLesson(Lesson lesson, List<Sentence> sentences) {
        if (lesson.getCreateTime() == null) {
            lesson.setCreateTime(LocalDateTime.now());
        }
        if (lesson.getViewCount() == null) {
            lesson.setViewCount(0);
        }
        if (lesson.getCoverColor() == null || lesson.getCoverColor().isBlank()) {
            lesson.setCoverColor("#2f6f6d");
        }
        lessonMapper.insert(lesson);
        if (sentences != null) {
            int seq = 1;
            for (Sentence s : sentences) {
                if (s.getEnText() == null || s.getEnText().isBlank()) {
                    continue;
                }
                s.setId(null);
                s.setLessonId(lesson.getId());
                s.setSeqNo(seq++);
                sentenceMapper.insert(s);
            }
        }
        return lesson.getId();
    }

    /** 删除听力材料并级联清理逐句、收藏与评论 */
    @Transactional
    public void deleteLesson(Long lessonId) {
        List<Sentence> sentences = sentenceMapper.selectByLessonId(lessonId);
        LambdaQueryWrapper<Word> wordWrapper = new LambdaQueryWrapper<>();
        for (Sentence s : sentences) {
            wordWrapper.or().eq(Word::getSentenceId, s.getId());
        }
        if (!sentences.isEmpty()) {
            wordMapper.delete(wordWrapper);
        }
        LambdaQueryWrapper<Comment> commentWrapper = new LambdaQueryWrapper<Comment>()
                .eq(Comment::getLessonId, lessonId);
        commentMapper.delete(commentWrapper);
        LambdaQueryWrapper<Sentence> sentenceWrapper = new LambdaQueryWrapper<Sentence>()
                .eq(Sentence::getLessonId, lessonId);
        sentenceMapper.delete(sentenceWrapper);
        lessonMapper.deleteById(lessonId);
    }
}

package com.example.englishlearning.service;

import com.example.englishlearning.entity.Comment;
import com.example.englishlearning.mapper.CommentMapper;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CommentService {

    private final CommentMapper commentMapper;

    public CommentService(CommentMapper commentMapper) {
        this.commentMapper = commentMapper;
    }

    public List<Comment> listByLesson(Long lessonId) {
        return commentMapper.selectByLessonId(lessonId);
    }

    public void addComment(Long lessonId, Long userId, String content) {
        Comment comment = new Comment();
        comment.setLessonId(lessonId);
        comment.setUserId(userId);
        comment.setContent(content == null ? "" : content.trim());
        comment.setCreateTime(LocalDateTime.now());
        commentMapper.insert(comment);
    }

    public void deleteById(Long id) {
        commentMapper.deleteById(id);
    }
}

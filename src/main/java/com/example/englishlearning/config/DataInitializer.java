package com.example.englishlearning.config;

import com.example.englishlearning.entity.Comment;
import com.example.englishlearning.entity.User;
import com.example.englishlearning.entity.Word;
import com.example.englishlearning.mapper.CommentMapper;
import com.example.englishlearning.mapper.UserMapper;
import com.example.englishlearning.mapper.WordMapper;
import com.example.englishlearning.util.PasswordUtil;
import java.time.LocalDateTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 首次启动时自动创建测试管理员账号与少量示例数据，
 * 保证部署到全新数据库后登录功能与演示内容立即可用。
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final CommentMapper commentMapper;
    private final WordMapper wordMapper;

    public DataInitializer(UserMapper userMapper, CommentMapper commentMapper, WordMapper wordMapper) {
        this.userMapper = userMapper;
        this.commentMapper = commentMapper;
        this.wordMapper = wordMapper;
    }

    @Override
    public void run(String... args) {
        if (userMapper.selectByUsername("admin") != null) {
            return;
        }
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(PasswordUtil.encode("123456"));
        admin.setEmail("admin@englishlearning.local");
        admin.setRole("admin");
        admin.setCreateTime(LocalDateTime.now());
        userMapper.insert(admin);

        Comment comment = new Comment();
        comment.setLessonId(1L);
        comment.setUserId(admin.getId());
        comment.setContent("第 2 句的 Could I have... 太实用了，点单时用这个比 I want 自然多了！");
        comment.setCreateTime(LocalDateTime.now());
        commentMapper.insert(comment);

        Word word = new Word();
        word.setUserId(admin.getId());
        word.setSentenceId(4L);
        word.setWord("to go");
        word.setPhonetic("/tə ɡoʊ/");
        word.setMeaning("外带，打包带走（= takeaway）");
        word.setCreateTime(LocalDateTime.now());
        wordMapper.insert(word);
    }
}

package com.example.englishlearning.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.englishlearning.entity.Comment;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {

    @Select("SELECT c.*, u.username AS username FROM comment c " +
            "LEFT JOIN user u ON c.user_id = u.id " +
            "WHERE c.lesson_id = #{lessonId} ORDER BY c.create_time DESC, c.id DESC")
    List<Comment> selectByLessonId(@Param("lessonId") Long lessonId);
}

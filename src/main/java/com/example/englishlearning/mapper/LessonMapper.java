package com.example.englishlearning.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.englishlearning.entity.Lesson;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface LessonMapper extends BaseMapper<Lesson> {

    @Select("SELECT l.*, c.name AS category_name, " +
            "(SELECT COUNT(*) FROM sentence s WHERE s.lesson_id = l.id) AS sentence_count " +
            "FROM lesson l LEFT JOIN category c ON l.category_id = c.id " +
            "ORDER BY l.create_time DESC, l.id DESC")
    List<Lesson> selectLessonsWithMeta();

    @Select("SELECT l.*, c.name AS category_name, " +
            "(SELECT COUNT(*) FROM sentence s WHERE s.lesson_id = l.id) AS sentence_count " +
            "FROM lesson l LEFT JOIN category c ON l.category_id = c.id " +
            "WHERE l.id = #{id}")
    Lesson selectLessonWithMeta(@Param("id") Long id);
}

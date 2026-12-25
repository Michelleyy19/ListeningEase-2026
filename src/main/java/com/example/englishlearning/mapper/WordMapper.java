package com.example.englishlearning.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.englishlearning.entity.Word;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface WordMapper extends BaseMapper<Word> {

    @Select("SELECT w.*, s.en_text AS en_text, s.lesson_id AS lesson_id, l.title AS lesson_title " +
            "FROM word w LEFT JOIN sentence s ON w.sentence_id = s.id " +
            "LEFT JOIN lesson l ON s.lesson_id = l.id " +
            "WHERE w.user_id = #{userId} ORDER BY w.create_time DESC, w.id DESC")
    List<Word> selectWordbook(@Param("userId") Long userId);
}

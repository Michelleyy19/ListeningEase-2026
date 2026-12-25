package com.example.englishlearning.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.englishlearning.entity.Sentence;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface SentenceMapper extends BaseMapper<Sentence> {
    @Select("SELECT * FROM sentence WHERE lesson_id = #{lessonId} ORDER BY seq_no ASC")
    List<Sentence> selectByLessonId(@Param("lessonId") Long lessonId);
}

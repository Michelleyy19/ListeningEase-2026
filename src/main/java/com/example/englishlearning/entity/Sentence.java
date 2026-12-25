package com.example.englishlearning.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("sentence")
public class Sentence {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long lessonId;
    private Integer seqNo;
    private String enText;
    private String cnText;
    private String tip;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getLessonId() { return lessonId; }
    public void setLessonId(Long lessonId) { this.lessonId = lessonId; }
    public Integer getSeqNo() { return seqNo; }
    public void setSeqNo(Integer seqNo) { this.seqNo = seqNo; }
    public String getEnText() { return enText; }
    public void setEnText(String enText) { this.enText = enText; }
    public String getCnText() { return cnText; }
    public void setCnText(String cnText) { this.cnText = cnText; }
    public String getTip() { return tip; }
    public void setTip(String tip) { this.tip = tip; }
}

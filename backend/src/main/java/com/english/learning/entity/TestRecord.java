package com.english.learning.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("test_record")
public class TestRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private String materialType;
    private Long materialId;
    private Integer totalScore;
    private Integer earnedScore;
    private Integer totalQuestions;
    private Integer correctCount;
    private String answers;
    private Integer timeSpent;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(exist = false)
    private String materialTitle;
}

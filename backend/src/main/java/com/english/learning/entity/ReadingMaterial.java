package com.english.learning.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("reading_material")
public class ReadingMaterial implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;
    private String content;
    private String summary;
    private String coverImage;
    private Long categoryId;
    private Long levelId;
    private Integer difficulty;
    private Integer wordCount;
    private Integer estimatedTime;
    private String tags;
    private Integer viewCount;
    private Integer status;
    private Long createdBy;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableField(exist = false)
    private String levelName;

    @TableField(exist = false)
    private String categoryName;

    @TableField(exist = false)
    private Integer questionCount;
}

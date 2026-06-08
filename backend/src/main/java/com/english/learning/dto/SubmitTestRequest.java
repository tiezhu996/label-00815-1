package com.english.learning.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class SubmitTestRequest {

    @NotBlank(message = "材料类型不能为空")
    private String materialType;

    @NotNull(message = "材料ID不能为空")
    private Long materialId;

    private List<AnswerItem> answers;

    private Integer timeSpent;

    @Data
    public static class AnswerItem {
        private Long questionId;
        private String answer;
    }
}

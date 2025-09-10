package com.globalfashion.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 回复评价请求DTO
 *
 * @author GlobalFashion
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReplyReviewRequest {

    /**
     * 回复内容
     */
    @NotNull(message = "回复内容不能为空")
    @Size(min = 5, max = 1000, message = "回复内容长度必须在5-1000个字符之间")
    private String content;
}
package com.globalfashion.common.response;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 分页请求类
 *
 * @author GlobalFashion
 */
@Schema(description = "分页请求参数")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class PageRequest {

    @Min(value = 0, message = "页码不能小于0")
    @Schema(description = "页码，从0开始", example = "0", defaultValue = "0")
    private Integer page = 0;

    @Min(value = 1, message = "每页大小不能小于1")
    @Max(value = 100, message = "每页大小不能超过100")
    @Schema(description = "每页大小", example = "10", defaultValue = "10")
    private Integer size = 10;

    @Schema(description = "排序字段", example = "createdAt")
    private String sort;

    @Schema(description = "排序方向", example = "desc", allowableValues = {"asc", "desc"})
    private String direction = "desc";
}

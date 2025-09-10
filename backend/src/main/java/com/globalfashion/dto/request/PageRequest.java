package com.globalfashion.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 分页请求DTO
 * 
 * @author GlobalFashion
 */
@Schema(description = "分页请求参数")
@Data
@NoArgsConstructor
@Accessors(chain = true)
public class PageRequest {

    @Schema(description = "页码，从1开始", example = "1")
    @Min(value = 1, message = "页码必须大于0")
    private Integer page = 1;

    @Schema(description = "每页大小", example = "20")
    @Min(value = 1, message = "每页大小必须大于0")
    @Max(value = 100, message = "每页大小不能超过100")
    private Integer size = 20;

    @Schema(description = "排序字段", example = "id")
    private String sort = "id";

    @Schema(description = "排序方向", example = "ASC", allowableValues = {"ASC", "DESC"})
    private String direction = "ASC";

    // 构造函数
    public PageRequest(Integer page, Integer size) {
        this.page = page;
        this.size = size;
    }

    public PageRequest(Integer page, Integer size, String sort, String direction) {
        this.page = page;
        this.size = size;
        this.sort = sort;
        this.direction = direction;
    }



    /**
     * 获取偏移量
     */
    public int getOffset() {
        return (page - 1) * size;
    }

    /**
     * 转换为Spring Data的分页对象
     */
    public org.springframework.data.domain.PageRequest toSpringPageRequest() {
        org.springframework.data.domain.Sort.Direction sortDirection = 
            "DESC".equalsIgnoreCase(direction) ? 
            org.springframework.data.domain.Sort.Direction.DESC : 
            org.springframework.data.domain.Sort.Direction.ASC;
        
        return org.springframework.data.domain.PageRequest.of(
            page - 1, 
            size, 
            org.springframework.data.domain.Sort.by(sortDirection, sort)
        );
    }


}
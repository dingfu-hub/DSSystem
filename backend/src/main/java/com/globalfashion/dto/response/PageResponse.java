package com.globalfashion.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 分页响应DTO
 * 
 * @param <T> 数据类型
 * @author GlobalFashion
 */
@Schema(description = "分页响应结果")
@Data
@Accessors(chain = true)
public class PageResponse<T> {

    @Schema(description = "数据列表")
    private List<T> content;

    @Schema(description = "总记录数", example = "100")
    private Long totalElements;

    @Schema(description = "总页数", example = "5")
    private Integer totalPages;

    @Schema(description = "当前页码", example = "1")
    private Integer currentPage;

    @Schema(description = "每页大小", example = "20")
    private Integer pageSize;

    @Schema(description = "是否为第一页", example = "true")
    private Boolean first;

    @Schema(description = "是否为最后一页", example = "false")
    private Boolean last;

    @Schema(description = "是否有下一页", example = "true")
    private Boolean hasNext;

    @Schema(description = "是否有上一页", example = "false")
    private Boolean hasPrevious;

    // 构造函数
    public PageResponse() {
        // 默认构造函数，用于静态方法创建
    }
    
    public PageResponse(List<T> content, Long totalElements, Integer currentPage, Integer pageSize) {
        this.content = content;
        this.totalElements = totalElements;
        this.currentPage = currentPage;
        this.pageSize = pageSize;
        this.totalPages = (int) Math.ceil((double) totalElements / pageSize);
        this.first = currentPage == 1;
        this.last = currentPage.equals(totalPages);
        this.hasNext = currentPage < totalPages;
        this.hasPrevious = currentPage > 1;
    }

    /**
     * 从Spring Data Page对象创建
     */
    public static <T> PageResponse<T> from(org.springframework.data.domain.Page<T> page) {
        PageResponse<T> response = new PageResponse<T>();
        response.content = page.getContent();
        response.totalElements = page.getTotalElements();
        response.totalPages = page.getTotalPages();
        response.currentPage = page.getNumber() + 1; // Spring Data从0开始，我们从1开始
        response.pageSize = page.getSize();
        response.first = page.isFirst();
        response.last = page.isLast();
        response.hasNext = page.hasNext();
        response.hasPrevious = page.hasPrevious();
        return response;
    }

    /**
     * 创建空的分页响应
     */
    public static <T> PageResponse<T> empty(Integer currentPage, Integer pageSize) {
        return new PageResponse<>(List.of(), 0L, currentPage, pageSize);
    }


}
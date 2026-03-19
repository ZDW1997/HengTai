package com.example.hengtai.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/**
 * 分页查询响应DTO
 * 用于封装分页查询的结果数据，包含总记录数、页码、每页大小等信息
 * @param <T> 数据项类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResponse<T> {
    private Long total;
    private Integer pages;
    private Integer current;
    private Integer size;
    private List<T> data;
}

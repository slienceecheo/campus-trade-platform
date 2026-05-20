package com.campus.trade.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class GoodsSearchDTO {

    private String keyword;

    private String category;

    private String condition;

    private BigDecimal minPrice;

    private BigDecimal maxPrice;

    private String sortBy;

    private String sortOrder;

    private Integer page;

    private Integer size;
}

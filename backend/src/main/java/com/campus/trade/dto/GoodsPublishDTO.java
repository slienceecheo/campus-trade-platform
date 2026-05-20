package com.campus.trade.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class GoodsPublishDTO {

    @NotBlank(message = "Title cannot be empty")
    private String title;

    @NotBlank(message = "Category cannot be empty")
    private String category;

    private String description;

    @NotBlank(message = "Condition cannot be empty")
    private String condition;

    @NotNull(message = "Price cannot be empty")
    @Positive(message = "Price must be positive")
    private BigDecimal price;

    private String images;
}

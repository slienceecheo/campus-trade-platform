package com.campus.trade.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReportDTO {

    @NotNull(message = "Goods ID cannot be empty")
    private Long goodsId;

    @NotBlank(message = "Report type cannot be empty")
    private String type;

    @NotBlank(message = "Description cannot be empty")
    private String description;
}

package com.campus.trade.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EvaluationDTO {

    @NotNull(message = "Order ID cannot be empty")
    private Long orderId;

    private Long revieweeId;

    @NotBlank(message = "Rating cannot be empty")
    private String rating;

    private String content;
}

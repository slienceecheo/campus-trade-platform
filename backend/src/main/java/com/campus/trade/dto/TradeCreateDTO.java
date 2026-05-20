package com.campus.trade.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TradeCreateDTO {

    @NotNull(message = "Goods ID cannot be empty")
    private Long goodsId;
}

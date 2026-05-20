package com.campus.trade.vo;

import com.campus.trade.entity.Goods;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class GoodsDetailVO {

    private Long id;
    private String title;
    private String category;
    private String description;
    private String condition;
    private BigDecimal price;
    private String images;
    private String status;
    private Long sellerId;
    private Integer viewCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private String sellerUsername;
    private String sellerAvatar;
    private Integer sellerCreditScore;

    public static GoodsDetailVO from(Goods goods) {
        GoodsDetailVO vo = new GoodsDetailVO();
        vo.setId(goods.getId());
        vo.setTitle(goods.getTitle());
        vo.setCategory(goods.getCategory());
        vo.setDescription(goods.getDescription());
        vo.setCondition(goods.getCondition());
        vo.setPrice(goods.getPrice());
        vo.setImages(goods.getImages());
        vo.setStatus(goods.getStatus());
        vo.setSellerId(goods.getSellerId());
        vo.setViewCount(goods.getViewCount());
        vo.setCreatedAt(goods.getCreatedAt());
        vo.setUpdatedAt(goods.getUpdatedAt());
        return vo;
    }
}

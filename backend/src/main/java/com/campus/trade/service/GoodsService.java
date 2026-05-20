package com.campus.trade.service;

import com.campus.trade.common.Result;
import com.campus.trade.dto.GoodsPublishDTO;
import com.campus.trade.dto.GoodsSearchDTO;
import org.springframework.web.multipart.MultipartFile;

public interface GoodsService {

    Result publishGoods(GoodsPublishDTO dto, Long sellerId);

    Result getGoodsList(Integer page, Integer size, String category);

    Result searchGoods(GoodsSearchDTO dto);

    Result getGoodsDetail(Long goodsId);

    Result getMyGoods(Long sellerId, Integer page, Integer size);

    Result updateGoodsStatus(Long goodsId, String status, Long userId);

    Result deleteGoods(Long goodsId, Long userId);

    Result uploadImages(MultipartFile[] files);
}

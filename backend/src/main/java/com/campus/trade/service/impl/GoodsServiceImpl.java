package com.campus.trade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.trade.common.Result;
import com.campus.trade.constants.GoodsStatus;
import com.campus.trade.dto.GoodsPublishDTO;
import com.campus.trade.dto.GoodsSearchDTO;
import com.campus.trade.entity.Goods;
import com.campus.trade.entity.User;
import com.campus.trade.mapper.GoodsMapper;
import com.campus.trade.mapper.UserMapper;
import com.campus.trade.service.GoodsService;
import com.campus.trade.vo.GoodsDetailVO;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class GoodsServiceImpl implements GoodsService {

    private final GoodsMapper goodsMapper;
    private final UserMapper userMapper;
    private final RabbitTemplate rabbitTemplate;
    private final RedisTemplate<String, Object> redisTemplate;

    @Value("${campus.upload.path}")
    private String uploadBasePath;

    @Override
    public Result publishGoods(GoodsPublishDTO dto, Long sellerId) {
        Goods goods = new Goods();
        goods.setTitle(dto.getTitle());
        goods.setCategory(dto.getCategory());
        goods.setDescription(dto.getDescription());
        goods.setCondition(dto.getCondition());
        goods.setPrice(dto.getPrice());
        goods.setImages(dto.getImages());
        goods.setSellerId(sellerId);
        goods.setStatus(GoodsStatus.PENDING_AUDIT);
        goods.setViewCount(0);

        goodsMapper.insert(goods);

        rabbitTemplate.convertAndSend("goods.audit.exchange", "goods.audit", goods.getId());

        return Result.success(goods);
    }

    @Override
    public Result getGoodsList(Integer page, Integer size, String category) {
        String cacheKey = "goods:list:page:" + page + ":size:" + size + ":cat:" + (category != null ? category : "");

        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return Result.success(cached);
        }

        Page<Goods> pageParam = new Page<>(page, size);
        QueryWrapper<Goods> wrapper = new QueryWrapper<>();
        wrapper.eq("status", GoodsStatus.ON_SALE);
        if (StringUtils.hasText(category)) {
            wrapper.eq("category", category);
        }
        wrapper.orderByDesc("created_at");

        Page<Goods> result = goodsMapper.selectPage(pageParam, wrapper);

        redisTemplate.opsForValue().set(cacheKey, result, 10, TimeUnit.MINUTES);

        return Result.success(result);
    }

    @Override
    public Result searchGoods(GoodsSearchDTO dto) {
        Page<Goods> pageParam = new Page<>(dto.getPage() != null ? dto.getPage() : 1,
                dto.getSize() != null ? dto.getSize() : 10);
        QueryWrapper<Goods> wrapper = new QueryWrapper<>();
        wrapper.eq("status", GoodsStatus.ON_SALE);

        if (StringUtils.hasText(dto.getKeyword())) {
            wrapper.and(w -> w.like("title", dto.getKeyword())
                    .or()
                    .like("description", dto.getKeyword()));
        }
        if (StringUtils.hasText(dto.getCategory())) {
            wrapper.eq("category", dto.getCategory());
        }
        if (StringUtils.hasText(dto.getCondition())) {
            wrapper.eq("condition", dto.getCondition());
        }
        if (dto.getMinPrice() != null) {
            wrapper.ge("price", dto.getMinPrice());
        }
        if (dto.getMaxPrice() != null) {
            wrapper.le("price", dto.getMaxPrice());
        }

        if (StringUtils.hasText(dto.getSortBy())) {
            boolean asc = "asc".equalsIgnoreCase(dto.getSortOrder());
            wrapper.orderBy(true, asc, dto.getSortBy());
        } else {
            wrapper.orderByDesc("created_at");
        }

        Page<Goods> result = goodsMapper.selectPage(pageParam, wrapper);
        return Result.success(result);
    }

    @Override
    public Result getGoodsDetail(Long goodsId) {
        Goods goods = goodsMapper.selectById(goodsId);
        if (goods == null) {
            return Result.error("Goods not found");
        }

        goods.setViewCount(goods.getViewCount() == null ? 1 : goods.getViewCount() + 1);
        goodsMapper.updateById(goods);

        GoodsDetailVO vo = GoodsDetailVO.from(goods);

        User seller = userMapper.selectById(goods.getSellerId());
        if (seller != null) {
            vo.setSellerUsername(seller.getUsername());
            vo.setSellerAvatar(seller.getAvatar());
            vo.setSellerCreditScore(seller.getCreditScore());
        }

        return Result.success(vo);
    }

    @Override
    public Result getMyGoods(Long sellerId, Integer page, Integer size) {
        Page<Goods> pageParam = new Page<>(page, size);
        QueryWrapper<Goods> wrapper = new QueryWrapper<>();
        wrapper.eq("seller_id", sellerId);
        wrapper.orderByDesc("created_at");

        Page<Goods> result = goodsMapper.selectPage(pageParam, wrapper);
        return Result.success(result);
    }

    @Override
    public Result updateGoodsStatus(Long goodsId, String status, Long userId) {
        Goods goods = goodsMapper.selectById(goodsId);
        if (goods == null) {
            return Result.error("Goods not found");
        }
        if (!goods.getSellerId().equals(userId)) {
            return Result.forbidden("You are not the owner of this goods");
        }

        goods.setStatus(status);
        goodsMapper.updateById(goods);
        return Result.success(goods);
    }

    @Override
    public Result deleteGoods(Long goodsId, Long userId) {
        Goods goods = goodsMapper.selectById(goodsId);
        if (goods == null) {
            return Result.error("Goods not found");
        }
        if (!goods.getSellerId().equals(userId)) {
            return Result.forbidden("You are not the owner of this goods");
        }

        goodsMapper.deleteById(goodsId);
        return Result.success();
    }

    @Override
    public Result uploadImages(MultipartFile[] files) {
        if (files == null || files.length == 0) {
            return Result.badRequest("No files provided");
        }

        Path goodsDir = Paths.get(uploadBasePath, "goods");
        if (!Files.exists(goodsDir)) {
            try {
                Files.createDirectories(goodsDir);
            } catch (IOException e) {
                return Result.error("Failed to create upload directory");
            }
        }

        String[] urls = new String[files.length];
        for (int i = 0; i < files.length; i++) {
            MultipartFile file = files[i];
            if (file.isEmpty()) {
                continue;
            }
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String filename = UUID.randomUUID().toString() + extension;
            Path targetPath = goodsDir.resolve(filename);
            try {
                file.transferTo(targetPath.toFile());
                urls[i] = "/uploads/goods/" + filename;
            } catch (IOException e) {
                return Result.error("Failed to upload file: " + originalFilename);
            }
        }

        return Result.success(urls);
    }
}

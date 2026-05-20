package com.campus.trade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.trade.common.Result;
import com.campus.trade.constants.GoodsStatus;
import com.campus.trade.dto.ReportDTO;
import com.campus.trade.entity.Goods;
import com.campus.trade.entity.Report;
import com.campus.trade.mapper.GoodsMapper;
import com.campus.trade.mapper.ReportMapper;
import com.campus.trade.service.NotificationService;
import com.campus.trade.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final ReportMapper reportMapper;
    private final GoodsMapper goodsMapper;
    private final NotificationService notificationService;

    @Override
    public Result submitReport(Long reporterId, ReportDTO dto) {
        Goods goods = goodsMapper.selectById(dto.getGoodsId());
        if (goods == null) {
            return Result.error("商品不存在");
        }

        Report report = new Report();
        report.setReporterId(reporterId);
        report.setGoodsId(dto.getGoodsId());
        report.setType(dto.getType());
        report.setDescription(dto.getDescription());
        report.setStatus("PENDING");
        reportMapper.insert(report);

        notificationService.createNotification(0L, "有新的举报待处理", "REPORT", report.getId());

        return Result.success();
    }

    @Override
    public Result getReportList(Integer page, Integer size, String status) {
        Page<Report> pageParam = new Page<>(page, size);
        QueryWrapper<Report> wrapper = new QueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("created_at");
        Page<Report> result = reportMapper.selectPage(pageParam, wrapper);
        return Result.success(result);
    }

    @Override
    public Result handleReport(Long reportId, boolean approved, String result, Long adminId) {
        Report report = reportMapper.selectById(reportId);
        if (report == null) {
            return Result.error("举报不存在");
        }
        if (!"PENDING".equals(report.getStatus())) {
            return Result.error("该举报已被处理");
        }

        if (approved) {
            report.setStatus("APPROVED");
            report.setResult(result);
            reportMapper.updateById(report);

            Goods goods = goodsMapper.selectById(report.getGoodsId());
            if (goods != null) {
                goods.setStatus(GoodsStatus.DELISTED);
                goodsMapper.updateById(goods);
                notificationService.createNotification(goods.getSellerId(), "您的商品因违规被下架", "GOODS_DELISTED", goods.getId());
            }
        } else {
            report.setStatus("REJECTED");
            report.setResult(result);
            reportMapper.updateById(report);
            notificationService.createNotification(report.getReporterId(), "您的举报已被驳回", "REPORT_REJECTED", reportId);
        }

        return Result.success();
    }

    @Override
    public Result getReportDetail(Long reportId) {
        Report report = reportMapper.selectById(reportId);
        if (report == null) {
            return Result.error("举报不存在");
        }
        return Result.success(report);
    }
}

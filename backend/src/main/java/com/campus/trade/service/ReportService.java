package com.campus.trade.service;

import com.campus.trade.common.Result;
import com.campus.trade.dto.ReportDTO;

public interface ReportService {

    Result submitReport(Long reporterId, ReportDTO dto);

    Result getReportList(Integer page, Integer size, String status);

    Result handleReport(Long reportId, boolean approved, String result, Long adminId);

    Result getReportDetail(Long reportId);
}

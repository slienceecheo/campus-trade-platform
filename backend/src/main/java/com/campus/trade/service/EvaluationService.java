package com.campus.trade.service;

import com.campus.trade.common.Result;
import com.campus.trade.dto.EvaluationDTO;

public interface EvaluationService {

    Result submitEvaluation(Long reviewerId, EvaluationDTO dto);

    Result getMyEvaluations(Long userId);

    Result getOrderEvaluation(Long orderId);
}

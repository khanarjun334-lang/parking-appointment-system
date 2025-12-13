package com.niit.hcw.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.niit.hcw.entity.*;
import com.niit.hcw.dto.ReviewSubmitRequest;

public interface LotReviewService extends IService<LotReview> {
    LotReview submit(Long userId, ReviewSubmitRequest req);
}

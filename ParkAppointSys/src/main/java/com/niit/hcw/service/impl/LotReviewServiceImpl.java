package com.niit.hcw.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hcw.entity.*;
import com.niit.hcw.mapper.*;
import com.niit.hcw.service.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.niit.hcw.dto.ReviewSubmitRequest;
import com.niit.hcw.common.ResultCode;
import com.niit.hcw.exception.BusinessException;
import java.math.BigDecimal;

@Service
public class LotReviewServiceImpl extends ServiceImpl<LotReviewMapper, LotReview> implements LotReviewService {

    private final ReservationMapper reservationMapper;
    private final ParkingLotMapper parkingLotMapper;

    public LotReviewServiceImpl(ReservationMapper reservationMapper, ParkingLotMapper parkingLotMapper) {
        this.reservationMapper = reservationMapper;
        this.parkingLotMapper = parkingLotMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LotReview submit(Long userId, ReviewSubmitRequest req) {
        Reservation reservation = reservationMapper.selectOne(new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getOrderNo, req.getOrderNo())
                .eq(Reservation::getUserId, userId));
        if (reservation == null) {
            throw new BusinessException(ResultCode.FAILED, "订单不存在");
        }
        if (!"completed".equals(reservation.getStatus())) {
            throw new BusinessException(ResultCode.FAILED, "订单未完成不可评价");
        }
        if (!req.getLotId().equals(reservation.getLotId())) {
            throw new BusinessException(ResultCode.FAILED, "停车场不匹配");
        }

        LotReview review = new LotReview();
        review.setLotId(req.getLotId());
        review.setUserId(userId);
        review.setOrderNo(req.getOrderNo());
        review.setScore(req.getScore());
        review.setContent(req.getContent());
        review.setImages(req.getImages());
        review.setIsAnonymous(req.getIsAnonymous());
        this.save(review);

        ParkingLot lot = parkingLotMapper.selectById(req.getLotId());
        if (lot != null) {
            int count = (lot.getReviewCount() == null ? 0 : lot.getReviewCount()) + 1;
            BigDecimal rating = lot.getRating() == null ? BigDecimal.valueOf(5.0) : lot.getRating();
            BigDecimal newRating = rating.multiply(BigDecimal.valueOf(count - 1))
                    .add(BigDecimal.valueOf(review.getScore()))
                    .divide(BigDecimal.valueOf(count), 1, java.math.RoundingMode.HALF_UP);
            ParkingLot update = new ParkingLot();
            update.setId(lot.getId());
            update.setReviewCount(count);
            update.setRating(newRating);
            parkingLotMapper.updateById(update);
        }

        return review;
    }
}

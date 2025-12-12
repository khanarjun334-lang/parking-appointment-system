package com.niit.hcw.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.niit.hcw.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("reservation_slots")
public class ReservationSlot extends BaseEntity {
    private Long reservationId;
    private Long spaceId;
    private LocalDateTime slotStart;
    private LocalDateTime slotEnd;
}

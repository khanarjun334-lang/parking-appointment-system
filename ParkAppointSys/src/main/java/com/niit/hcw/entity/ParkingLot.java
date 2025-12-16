package com.niit.hcw.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.niit.hcw.common.FullEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("parking_lots")
public class ParkingLot extends FullEntity {
    private Long operatorId;
    private String name;
    private String address;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private Integer totalSpaces;
    private Integer availableSpaces;
    private Integer enabled;
    private String bizHours;
    private BigDecimal rating;
    private Integer reviewCount;
    private String tags; // JSON string
    private String priceDesc;
    private String imageUrl;
    private String images; // JSON string for multiple images
    private String qualificationUrl;
}

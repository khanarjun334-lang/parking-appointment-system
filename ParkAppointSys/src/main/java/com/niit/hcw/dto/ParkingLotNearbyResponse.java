package com.niit.hcw.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ParkingLotNearbyResponse {
    private Long id;
    private String name;
    private String address;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private Integer availableSpaces;
    private Integer totalSpaces;
    private BigDecimal rating;
    private Integer reviewCount;
    private Double distanceKm;
}

package com.niit.hcw.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hcw.entity.ParkingLot;
import com.niit.hcw.mapper.ParkingLotMapper;
import com.niit.hcw.service.ParkingLotService;
import org.springframework.stereotype.Service;

@Service
public class ParkingLotServiceImpl extends ServiceImpl<ParkingLotMapper, ParkingLot> implements ParkingLotService {
}

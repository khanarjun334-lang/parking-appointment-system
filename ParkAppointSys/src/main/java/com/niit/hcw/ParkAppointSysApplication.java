package com.niit.hcw;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.niit.hcw.mapper")
public class ParkAppointSysApplication {

    public static void main(String[] args) {
        SpringApplication.run(ParkAppointSysApplication.class, args);
    }

}

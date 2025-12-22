package com.niit.hcw.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.niit.hcw.entity.*;

/**
 * 运营商服务接口
 * Requirements: 5.5
 */
public interface OperatorService extends IService<Operator> {

    /**
     * 创建运营商并自动初始化账户
     * 
     * @param operator 运营商实体
     * @return 创建后的运营商（包含ID）
     * Requirements: 5.5
     */
    Operator createOperatorWithAccount(Operator operator);

    /**
     * 为指定运营商初始化账户（如果不存在）
     * 
     * @param operatorId 运营商ID
     * @return 运营商账户
     * Requirements: 5.5
     */
    OperatorAccount initOperatorAccount(Long operatorId);

    /**
     * 为所有现有运营商补充账户记录
     * 
     * @return 新创建的账户数量
     * Requirements: 5.5
     */
    int initAllOperatorAccounts();

    /**
     * 获取运营商账户（如果不存在则初始化）
     * 
     * @param operatorId 运营商ID
     * @return 运营商账户
     * Requirements: 5.5
     */
    OperatorAccount getOrInitOperatorAccount(Long operatorId);
}

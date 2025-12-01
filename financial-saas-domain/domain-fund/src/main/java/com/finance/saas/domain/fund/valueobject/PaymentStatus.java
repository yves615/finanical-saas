package com.finance.saas.domain.fund.valueobject;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 付款状态值对象
 *
 * @author Financial System
 */
@Getter
@AllArgsConstructor
public enum PaymentStatus {
    
    PENDING("PENDING", "待支付"),
    PROCESSING("PROCESSING", "支付处理中"),
    SUCCESS("SUCCESS", "支付成功"),
    FAILED("FAILED", "支付失败"),
    CANCELLED("CANCELLED", "已取消");

    private final String code;
    private final String name;
}

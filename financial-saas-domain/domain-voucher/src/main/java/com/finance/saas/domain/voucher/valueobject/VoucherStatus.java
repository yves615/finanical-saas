package com.finance.saas.domain.voucher.valueobject;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 凭证状态值对象
 *
 * @author Financial System
 */
@Getter
@AllArgsConstructor
public enum VoucherStatus {
    
    /**
     * 草稿
     */
    DRAFT("DRAFT", "草稿"),
    
    /**
     * 待审核
     */
    PENDING("PENDING", "待审核"),
    
    /**
     * 已过账
     */
    POSTED("POSTED", "已过账"),
    
    /**
     * 已冲销
     */
    REVERSED("REVERSED", "已冲销");

    private final String code;
    private final String name;
}

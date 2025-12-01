package com.finance.saas.common.core.domain;

import java.io.Serializable;

/**
 * 领域事件基类
 *
 * @author Financial System
 */
public interface DomainEvent extends Serializable {
    
    /**
     * 获取事件ID
     */
    String getEventId();
    
    /**
     * 获取租户ID
     */
    String getTenantId();
    
    /**
     * 获取事件时间戳
     */
    Long getTimestamp();
    
    /**
     * 获取事件类型
     */
    String getEventType();
}

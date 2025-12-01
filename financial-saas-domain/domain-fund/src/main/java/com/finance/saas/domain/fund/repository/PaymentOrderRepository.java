package com.finance.saas.domain.fund.repository;

import com.finance.saas.domain.fund.entity.PaymentOrder;

import java.util.List;
import java.util.Optional;

/**
 * 付款单仓储接口
 *
 * @author Financial System
 */
public interface PaymentOrderRepository {
    
    PaymentOrder save(PaymentOrder paymentOrder);
    Optional<PaymentOrder> findById(Long paymentOrderId);
    List<PaymentOrder> findByExpenseReportId(Long expenseReportId);
    List<PaymentOrder> findPendingOrders(String tenantId);
    String generatePaymentOrderNo(String tenantId);
}

package com.finance.saas.domain.voucher.repository;

import com.finance.saas.domain.voucher.entity.AccountingVoucher;

import java.util.List;
import java.util.Optional;

/**
 * 凭证仓储接口
 *
 * @author Financial System
 */
public interface AccountingVoucherRepository {
    
    /**
     * 保存凭证
     */
    AccountingVoucher save(AccountingVoucher voucher);

    /**
     * 根据ID查询凭证
     */
    Optional<AccountingVoucher> findById(Long voucherId);

    /**
     * 根据凭证号查询
     */
    Optional<AccountingVoucher> findByVoucherNo(String voucherNo);

    /**
     * 查询草稿状态凭证
     */
    List<AccountingVoucher> findDraftVouchers(String tenantId);

    /**
     * 查询已过账凭证
     */
    List<AccountingVoucher> findPostedVouchers(String tenantId, String accountingPeriod);

    /**
     * 生成凭证号
     */
    String generateVoucherNo(String tenantId, String accountingPeriod);
}

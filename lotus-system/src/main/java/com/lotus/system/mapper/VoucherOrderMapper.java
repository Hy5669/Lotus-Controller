package com.lotus.system.mapper;

import com.lotus.system.domain.VoucherOrder;
import org.apache.ibatis.annotations.Param;

public interface VoucherOrderMapper
{
    int insertVoucherOrder(VoucherOrder order);

    int countByUserIdAndVoucherId(@Param("userId") Long userId, @Param("voucherId") Long voucherId);
}

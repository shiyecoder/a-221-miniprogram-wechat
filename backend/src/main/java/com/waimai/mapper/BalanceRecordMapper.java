package com.waimai.mapper;

import com.waimai.entity.BalanceRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface BalanceRecordMapper {

    int insert(BalanceRecord record);

    List<BalanceRecord> selectByUserId(@Param("userId") Long userId);
}

package com.gengyibo.lawsystem.mapper.application;

import com.gengyibo.lawsystem.entity.Application.LawyerCancelRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface LawyerCancelRecordMapper {
    
    /**
     * 插入注销记录
     */
    int insert(LawyerCancelRecord record);
    
    /**
     * 根据用户 ID 查询注销记录
     */
    List<LawyerCancelRecord> selectByUserId(@Param("userId") Long userId);
    
    /**
     * 根据律师 ID 查询注销记录
     */
    LawyerCancelRecord selectByLawyerId(@Param("lawyerId") Integer lawyerId);
}

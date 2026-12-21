package com.gengyibo.lawsystem.mapper.application;

import com.gengyibo.lawsystem.entity.Application.LawyerApplication;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface LawyerApplicationMapper {
    
    int insert(LawyerApplication lawyerApplication);
    
    int update(LawyerApplication lawyerApplication);
    
    LawyerApplication selectById(@Param("id") Long id);
    
    List<LawyerApplication> selectByUserId(@Param("userId") Long userId);
    
    LawyerApplication selectByUserIdAndStatus(@Param("userId") Long userId, @Param("status") Integer status);
    
    int deleteById(@Param("id") Long id);
}

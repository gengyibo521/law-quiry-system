package com.gengyibo.lawsystem.mapper.application;

import com.gengyibo.lawsystem.entity.Application.LawyerApplicationExperience;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface LawyerApplicationExperienceMapper {
    
    int insert(LawyerApplicationExperience experience);
    
    int insertBatch(@Param("experiences") List<LawyerApplicationExperience> experiences);
    
    List<LawyerApplicationExperience> selectByApplicationId(@Param("applicationId") Long applicationId);
    
    int deleteByApplicationId(@Param("applicationId") Long applicationId);
    
    int deleteById(@Param("id") Long id);
}

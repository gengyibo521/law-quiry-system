package com.gengyibo.lawsystem.mapper;

import com.gengyibo.lawsystem.entity.humanEntity.LawyerExperience;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface LawyerExperienceMapper {
    
    List<LawyerExperience> selectByLawyerId(@Param("lawyerId") Integer lawyerId);
    
    LawyerExperience selectById(@Param("id") Integer id);
    
    int insert(LawyerExperience experience);
    
    int updateById(LawyerExperience experience);
    
    int deleteById(@Param("id") Integer id);

    /**
     * 根据律师 ID 批量删除经历
     * @param lawyerId 律师 ID
     * @return 影响行数
     */
    int deleteByLawyerId(@Param("lawyerId") Integer lawyerId);


}

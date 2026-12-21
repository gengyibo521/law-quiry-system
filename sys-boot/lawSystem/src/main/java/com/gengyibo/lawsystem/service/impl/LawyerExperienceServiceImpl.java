package com.gengyibo.lawsystem.service.impl;

import com.gengyibo.lawsystem.common.RagAnnotation;
import com.gengyibo.lawsystem.common.Result;
import com.gengyibo.lawsystem.dto.lawerDto.LawyerExperienceCreateDTO;
import com.gengyibo.lawsystem.dto.lawerDto.LawyerExperienceDTO;
import com.gengyibo.lawsystem.entity.humanEntity.LawyerDetail;
import com.gengyibo.lawsystem.entity.humanEntity.LawyerExperience;
import com.gengyibo.lawsystem.mapper.LawyerDetailMapper;
import com.gengyibo.lawsystem.mapper.LawyerExperienceMapper;
import com.gengyibo.lawsystem.service.LawyerExperienceService;
import com.gengyibo.lawsystem.service.UserService;
import com.gengyibo.lawsystem.utils.GengerateInfoUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class LawyerExperienceServiceImpl implements LawyerExperienceService {

    @Autowired
    private LawyerDetailMapper lawyerDetailMapper;

    @Autowired
    private LawyerExperienceMapper lawyerExperienceMapper;

    @Autowired
    private UserService userService;



    @Override
    public Result<List<LawyerExperienceDTO>> getExperiencesByLawyerId(Integer lawyerId) {
        if (lawyerId == null || lawyerId <= 0) {
            return Result.error(400, "律师ID 为正整数，参数格式错误");
        }

        // 校验律师是否存在
        LawyerDetail lawyerDetail = lawyerDetailMapper.selectById(lawyerId);
        if (lawyerDetail == null) {
            return Result.error(404, "律师信息不存在，无相关经历");
        }

        // 查询该律师的所有经历
        List<LawyerExperience> experiences = lawyerExperienceMapper.selectByLawyerId(lawyerId);
        
        // 转换为 DTO
        List<LawyerExperienceDTO> dtoList = new ArrayList<>();
        for (LawyerExperience experience : experiences) {
            LawyerExperienceDTO dto = new LawyerExperienceDTO();
            BeanUtils.copyProperties(experience, dto);
            dtoList.add(dto);
        }

        return Result.success(dtoList);
    }

    @Override
    @Transactional
    public Result<Void> deleteExperience(Integer id) {
        if (id == null || id <= 0) {
            return Result.error(400, "参数错误：ID 为正整数");
        }
        //根据id查询查询lawerId
        LawyerExperience experience = lawyerExperienceMapper.selectById(id);
        int rows = lawyerExperienceMapper.deleteById(id);
        //更新向量数据库
        endOperation(experience.getLawyerId());
        if (rows > 0) {
            return Result.success(null);
        }
        return Result.error(500, "服务器内部错误，删除经历失败");
    }

    /**
     * 修改律师经历
     * @param id
     * @param createDTO
     * @return
     */
    @Override
    @Transactional
    public Result<Object> updateExperience(Integer id, LawyerExperienceCreateDTO createDTO) {
        // 1. 校验ID
        if (id == null || id <= 0) {
            return Result.error(400, "参数错误：ID 为正整数");
        }

        // 2. 调用公共校验（抽取出去的）
        Result<Object> checkResult = validateExperienceDTO(createDTO);
        if (checkResult != null) {
            return checkResult;
        }

        // ========== 下面写你的更新逻辑 ==========
        LawyerExperience experience = new LawyerExperience();
        experience.setId(id); // 设置经验 ID
        experience.setLawyerId(createDTO.getLawyerId()); // 设置律师 ID
        experience.setStartTime(LocalDate.parse(createDTO.getStartTime()));

        // 设置结束时间
        if (createDTO.getEndTime() != null && !createDTO.getEndTime().trim().isEmpty()) {
            experience.setEndTime(LocalDate.parse(createDTO.getEndTime()));
        } else {
            experience.setEndTime(null);
        }

        // 设置经历内容
        experience.setExperienceContent(createDTO.getExperienceContent());
        lawyerExperienceMapper.updateById(experience);
        //更新向量数据库
        endOperation(createDTO.getLawyerId());
        return Result.success(1);
    }

    /**
     * 新增律师经历
     * @param createDTO
     * @return
     */

    @Override
    @RagAnnotation
    @Transactional
    public Result<Integer> createExperience(LawyerExperienceCreateDTO createDTO) {
        // 调用公共校验
        Result<Object> checkResult = validateExperienceDTO(createDTO);
        if (checkResult != null) {
            return Result.error(checkResult.getCode(), checkResult.getMsg());
        }

        // 创建实体
        LawyerExperience experience = new LawyerExperience();
        experience.setLawyerId(createDTO.getLawyerId());
        experience.setStartTime(LocalDate.parse(createDTO.getStartTime()));

        if (createDTO.getEndTime() != null && !createDTO.getEndTime().trim().isEmpty()) {
            experience.setEndTime(LocalDate.parse(createDTO.getEndTime()));
        } else {
            experience.setEndTime(null);
        }

        experience.setExperienceContent(createDTO.getExperienceContent());

        int rows = lawyerExperienceMapper.insert(experience);
        //更新向量数据库
        endOperation(createDTO.getLawyerId());
        return rows > 0 ? Result.success(experience.getId()) : Result.error(500, "新增失败");
    }


    // ===================== 抽出来的公共校验方法 =====================
    private Result<Object> validateExperienceDTO(LawyerExperienceCreateDTO createDTO) {
        // 1. 律师ID校验
        if (createDTO.getLawyerId() == null || createDTO.getLawyerId() <= 0) {
            return Result.error(400, "律师ID必须为正整数");
        }

        // 2. 开始时间非空 + 格式
        if (createDTO.getStartTime() == null || createDTO.getStartTime().trim().isEmpty()) {
            return Result.error(400, "开始时间不能为空，格式为 yyyy-MM-dd");
        }
        if (!createDTO.getStartTime().matches("\\d{4}-\\d{2}-\\d{2}")) {
            return Result.error(400, "开始时间格式错误，正确格式：yyyy-MM-dd");
        }

        // 3. 经历内容校验
        if (createDTO.getExperienceContent() == null || createDTO.getExperienceContent().trim().isEmpty()) {
            return Result.error(400, "经历内容不能为空");
        }
        if (createDTO.getExperienceContent().length() > 500) {
            return Result.error(400, "经历内容长度不能超过 500 字符");
        }

        // 4. 结束时间格式校验
        if (createDTO.getEndTime() != null && !createDTO.getEndTime().trim().isEmpty()) {
            String endTime = createDTO.getEndTime().trim();
            if (!endTime.matches("\\d{4}-\\d{2}-\\d{2}")) {
                return Result.error(400, "结束时间格式错误，正确格式：yyyy-MM-dd");
            }
            // 时间先后逻辑
            if (createDTO.getStartTime().compareTo(endTime) > 0) {
                return Result.error(400, "开始时间不能晚于结束时间");
            }
        }

        // 5. 律师是否存在
        LawyerDetail lawyer = lawyerDetailMapper.selectById(createDTO.getLawyerId());
        if (lawyer == null) {
            return Result.error(404, "关联律师不存在，无法操作");
        }

        // 校验通过返回 null
        return null;
    }

    private void endOperation(Integer lawerId) {
        //:在修改经验成功之后，要重新查询律师全部信息生成档案，并且生成
        LawyerDetail lawyerDetail = userService.getLawyerById(lawerId);
        try {
            GengerateInfoUtil.generateInfo(lawyerDetail);
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> deleteExperiencesByLawyerId(Integer lawyerId) {
        try {
            if (lawyerId == null) {
                return Result.error(400, "律师 ID 不能为空");
            }

            int rows = lawyerExperienceMapper.deleteByLawyerId(lawyerId);
            log.info("批量删除律师经历成功 - 律师 ID: {}, 删除行数：{}", lawyerId, rows);

            return Result.success(null);
        } catch (Exception e) {
            log.error("批量删除律师经历失败", e);
            return Result.error(500, "批量删除失败：" + e.getMessage());
        }
    }
}

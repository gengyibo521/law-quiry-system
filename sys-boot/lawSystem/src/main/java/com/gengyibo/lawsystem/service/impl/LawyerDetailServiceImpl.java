package com.gengyibo.lawsystem.service.impl;

//import com.github.pagehelper.PageHelper;
//import com.github.pagehelper.PageInfo;
import com.gengyibo.lawsystem.AiService.VectorUpdateService;
import com.gengyibo.lawsystem.common.Result;
import com.gengyibo.lawsystem.dto.lawerDto.LawyerCancelDTO;
import com.gengyibo.lawsystem.dto.lawerDto.LawyerQueryDTO;
import com.gengyibo.lawsystem.dto.user.UpdateUserDTO;
import com.gengyibo.lawsystem.entity.Application.LawyerApplication;
import com.gengyibo.lawsystem.entity.Application.LawyerCancelRecord;
import com.gengyibo.lawsystem.entity.humanEntity.LawyerDetail;
import com.gengyibo.lawsystem.entity.humanEntity.SysUserInfo;
import com.gengyibo.lawsystem.mapper.LawyerDetailMapper;
import com.gengyibo.lawsystem.mapper.UserMapper;
import com.gengyibo.lawsystem.mapper.application.LawyerApplicationMapper;
import com.gengyibo.lawsystem.mapper.application.LawyerCancelRecordMapper;
import com.gengyibo.lawsystem.service.LawyerDetailService;
import com.gengyibo.lawsystem.service.LawyerExperienceService;
import com.gengyibo.lawsystem.service.LawyerSystemPromptService;
import com.gengyibo.lawsystem.service.UserService;
import com.gengyibo.lawsystem.utils.GengerateInfoUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class LawyerDetailServiceImpl implements LawyerDetailService {

    @Autowired
    private LawyerDetailMapper lawyerDetailMapper;

    @Override
    public Result<Integer> addLawyer(LawyerDetail lawyerDetail) {
        // 校验身份证号是否已存在
        LawyerDetail existLawyer = lawyerDetailMapper.selectByIdCard(lawyerDetail.getLawyerIdCard());
        if (existLawyer != null) {
            return Result.error(409, "律师身份证号已存在");
        }

        // 校验评分范围
        if (lawyerDetail.getRating() != null) {
            if (lawyerDetail.getRating().compareTo(BigDecimal.ZERO) < 0 || 
                lawyerDetail.getRating().compareTo(new BigDecimal("10.0")) > 0) {
                return Result.error(400, "评分必须在 0-10.0 之间");
            }
        }

        // 设置默认值
        if (lawyerDetail.getReviewCount() == null) {
            lawyerDetail.setReviewCount(0);
        }
        if (lawyerDetail.getRating() == null) {
            lawyerDetail.setRating(new BigDecimal("0.0"));
        }

        int rows = lawyerDetailMapper.insert(lawyerDetail);
        if (rows > 0) {
            return Result.success(lawyerDetail.getId());
        } else {
            return Result.error("添加失败");
        }
    }

    @Autowired
    private UserService userService;
    @Autowired
    private VectorUpdateService vectorUpdateService;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private LawyerApplicationMapper lawyerApplicationMapper;

    @Autowired
    private LawyerExperienceService lawyerExperienceService;

    @Autowired
    private LawyerCancelRecordMapper lawyerCancelRecordMapper;

    @Autowired
    private LawyerSystemPromptService lawyerSystemPromptService;

    @Override
    @Transactional
    public Result<Void> updateLawyer(Integer id, LawyerDetail lawyerDetail) {
        // 检查律师是否存在
        LawyerDetail existLawyer = lawyerDetailMapper.selectById(id);
        if (existLawyer == null) {
            return Result.error(404, "律师信息不存在");
        }

        // 如果修改了身份证号，需要校验新身份证号是否已被使用
        if (lawyerDetail.getLawyerIdCard() != null && !lawyerDetail.getLawyerIdCard().equals(existLawyer.getLawyerIdCard())) {
            LawyerDetail checkLawyer = lawyerDetailMapper.selectByIdCard(lawyerDetail.getLawyerIdCard());
            if (checkLawyer != null) {
                return Result.error(409, "律师身份证号已存在");
            }
        }

        // 校验评分范围
        if (lawyerDetail.getRating() != null) {
            if (lawyerDetail.getRating().compareTo(BigDecimal.ZERO) < 0 || 
                lawyerDetail.getRating().compareTo(new BigDecimal("10.0")) > 0) {
                return Result.error(400, "评分必须在 0-10.0 之间");
            }
        }

        lawyerDetail.setId(id);
        int rows = lawyerDetailMapper.updateById(lawyerDetail);
        //更新向量数据库
        endOperation(existLawyer.getId());
        if (rows > 0) {
            return Result.success(null);
        } else {
            return Result.error("修改失败");
        }
    }

    @Override
    public Result<Void> deleteLawyer(Integer id) {
        LawyerDetail existLawyer = lawyerDetailMapper.selectById(id);
        if (existLawyer == null) {
            return Result.error(404, "律师信息不存在");
        }

        int rows = lawyerDetailMapper.deleteById(id);
        if (rows > 0) {
            return Result.success(null);
        } else {
            return Result.error("删除失败");
        }
    }

    @Override
    public Result<LawyerDetail> getLawyerById(Integer id) {
        LawyerDetail lawyerDetail = lawyerDetailMapper.selectById(id);
        if (lawyerDetail == null) {
            return Result.error(404, "律师信息不存在");
        }
        return Result.success(lawyerDetail);
    }

    @Override
    public Result<Object> getLawyerList(LawyerQueryDTO queryDTO) {
        // 校验排序字段
        if (queryDTO.getSortField() != null && !queryDTO.getSortField().isEmpty()) {
            List<String> validFields = List.of("rating", "practice_year", "review_count");
            if (!validFields.contains(queryDTO.getSortField())) {
                queryDTO.setSortField(null);
            }
        }

        // 校验排序类型
        if (queryDTO.getSortType() != null && !queryDTO.getSortType().isEmpty()) {
            if (!"asc".equalsIgnoreCase(queryDTO.getSortType()) && 
                !"desc".equalsIgnoreCase(queryDTO.getSortType())) {
                queryDTO.setSortType("desc");
            }
        }

        // 计算分页起始位置
        int page = Math.max(1, queryDTO.getPage());
        int size = Math.min(100, Math.max(1, queryDTO.getSize()));


        PageHelper.startPage(page, size);
        List<LawyerDetail> list = lawyerDetailMapper.selectList(queryDTO);
        PageInfo<LawyerDetail> pageInfo = new PageInfo<>(list);

        Map<String, Object> result = new HashMap<>();
        result.put("total", pageInfo.getTotal());
        result.put("pages", pageInfo.getPages());
        result.put("current", page);
        result.put("size", size);
        result.put("list", list);

        return Result.success(result);
    }

    @Override
    public Result<List<LawyerDetail>> batchQueryLawyers(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.success(List.of());
        }
        List<LawyerDetail> lawyers = lawyerDetailMapper.selectBatchIds(ids);
        return Result.success(lawyers);
    }

    private void endOperation(Integer lawerId) {
        LawyerDetail lawyerDetail = userService.getLawyerById(lawerId);
        try {
            GengerateInfoUtil.generateInfo(lawyerDetail);
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> cancelLawyer(LawyerCancelDTO cancelDTO) {
        try {
            Long userId = cancelDTO.getUserId();
            Integer lawyerId = cancelDTO.getLawyerId();

            // 1. 参数校验
            if (userId == null || lawyerId == null) {
                return Result.error(400, "用户 ID 和律师 ID 不能为空");
            }

            // 2. 查询律师信息是否存在
            LawyerDetail existLawyer = lawyerDetailMapper.selectById(lawyerId);
            if (existLawyer == null) {
                return Result.error(404, "未找到该律师信息");
            }
            // 3. 查询用户信息
            SysUserInfo userInfo = userMapper.getUserInfoById(userId);
            if (userInfo == null) {
                return Result.error(404, "用户不存在");
            }

            // 4. 检查该律师是否已经注销
            if (userInfo.getIsLawyer() == 0) {
                return Result.error(400, "该律师账号已注销");
            }

            // 5. 查询该用户的律师申请记录（状态为已接受的）
            List<LawyerApplication> applications = lawyerApplicationMapper.selectByUserId(userId);
            LawyerApplication activeApplication = null;
            for (LawyerApplication app : applications) {
                if (app.getStatus() == 3) { // 3-已接受
                    activeApplication = app;
                    break;
                }
            }

            if (activeApplication == null) {
                return Result.error(404, "未找到有效的律师申请记录");
            }

            // ✅ 6. 【新增】保存注销记录
            LawyerCancelRecord cancelRecord = new LawyerCancelRecord();
            cancelRecord.setUserId(userId);
            cancelRecord.setLawyerId(lawyerId);
            cancelRecord.setLawyerName(existLawyer.getLawyerName());
            cancelRecord.setLawFirm(existLawyer.getLawFirm());
            cancelRecord.setArea(existLawyer.getArea());
            cancelRecord.setExpertise(existLawyer.getExpertise());
            cancelRecord.setCancelReason(cancelDTO.getReason());
            cancelRecord.setPreviousStatus(1); // 1-律师
            cancelRecord.setCurrentStatus(0); // 0-普通用户
            cancelRecord.setCancelTime(LocalDateTime.now());
            cancelRecord.setOperatorId(userId); // 用户自己操作
            lawyerCancelRecordMapper.insert(cancelRecord);
            log.info("✅ 已保存注销记录 - 记录 ID: {}", cancelRecord.getId());

            // 7. 更新用户表：将律师状态改为普通用户
            UpdateUserDTO updateUserDTO = new UpdateUserDTO();
            updateUserDTO.setId(userId);
            updateUserDTO.setIsLawyer(0); // 设置为普通用户
            updateUserDTO.setLawyerId(null); // 清空律师 ID 关联
            userMapper.updateUserInfo(updateUserDTO);

            // 8. 删除 lawyer_detail 表中的信息
            lawyerDetailMapper.deleteById(lawyerId);

            // 9. 删除 lawyer_experience 表中的信息
            lawyerExperienceService.deleteExperiencesByLawyerId(lawyerId);

            // 10. 更新 lawyer_application 表：状态改为"已注销"（5）
            LawyerApplication updateApp = new LawyerApplication();
            updateApp.setId(activeApplication.getId());
            updateApp.setStatus(5); // 5-已注销
            updateApp.setUpdateTime(LocalDateTime.now());
            lawyerApplicationMapper.update(updateApp);

            // 11. 删除本地律师档案文件
            GengerateInfoUtil.deleteLawyerFile(lawyerId);
            //11+1 删除提示词
            lawyerSystemPromptService.deletePrompt(lawyerId.toString());
            // 12. 删除向量数据库中的相关向量
            try {
                String filename = lawyerId + ".txt";
                vectorUpdateService.deleteVector("file_name", filename);
                System.out.println("✅ 向量数据库中的律师档案已删除：" + filename);
            } catch (Exception e) {
                System.err.println("⚠️ 删除向量失败，但继续执行：" + e.getMessage());
            }

            // 13. 记录注销日志
            log.info("律师注销成功 - 用户 ID: {}, 律师 ID: {}, 原因：{}", userId, lawyerId, cancelDTO.getReason());

            return Result.success(null);

        } catch (Exception e) {
            log.error("律师注销失败", e);
            e.printStackTrace();
            return Result.error(500, "注销失败：" + e.getMessage());
        }
    }
}

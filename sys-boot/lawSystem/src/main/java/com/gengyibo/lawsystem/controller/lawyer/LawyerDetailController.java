package com.gengyibo.lawsystem.controller.lawyer;

import com.gengyibo.lawsystem.common.Result;
import com.gengyibo.lawsystem.dto.lawerDto.*;
import com.gengyibo.lawsystem.entity.humanEntity.LawyerDetail;
import com.gengyibo.lawsystem.service.LawyerDetailService;
import com.gengyibo.lawsystem.service.LawyerExperienceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

//import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/v1/lawyer")
@Tag(name = "律师详情接口")
public class LawyerDetailController {
    @Autowired
    private LawyerExperienceService lawyerExperienceService;
    @Autowired
    private LawyerDetailService lawyerDetailService;

    @PostMapping
    @Operation(summary = "添加律师")
    public Result<Integer> addLawyer(@RequestBody LawyerDetail lawyerDetail) {
        return lawyerDetailService.addLawyer(lawyerDetail);
    }

    @GetMapping("/list")
    @Operation(summary = "获取律师列表")
    public Result<Object> getLawyerList(LawyerQueryDTO queryDTO) {
        return lawyerDetailService.getLawyerList(queryDTO);
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据律师ID获取律师详情")
    public Result<LawyerDetail> getLawyerById(@PathVariable Integer id) {
        return lawyerDetailService.getLawyerById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新律师信息")
    public Result<Void> updateLawyer(@PathVariable Integer id, @RequestBody LawyerDetail lawyerDetail) {
        return lawyerDetailService.updateLawyer(id, lawyerDetail);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除律师")
    public Result<Void> deleteLawyer(@PathVariable Integer id) {
        return lawyerDetailService.deleteLawyer(id);
    }

    @PostMapping("/batch")
    @Operation(summary = "批量查询律师详情")
    public Result<List<LawyerDetail>> batchQueryLawyers(@RequestBody BatchQueryDTO batchQueryDTO) {
        return lawyerDetailService.batchQueryLawyers(batchQueryDTO.getIds());
    }
    //获取律师经历
    @GetMapping("/experience/{lawyerId}")
    @Operation(summary = "根据律师ID获取律师经历")
    public Result<List<LawyerExperienceDTO>> getExperiencesByLawyerId(@PathVariable Integer lawyerId) {
        return lawyerExperienceService.getExperiencesByLawyerId(lawyerId);
    }
    //添加经历
    @PostMapping("/experience")
    @Operation(summary = "添加律师经历")
    public Result<Integer> createExperience(@RequestBody LawyerExperienceCreateDTO createDTO) {
        return lawyerExperienceService.createExperience(createDTO);
    }
    //删除经历
    @DeleteMapping("/experience/{id}")
    @Operation(summary = "删除律师经历")
    public Result<Void> deleteExperience(@PathVariable Integer id) {
        return lawyerExperienceService.deleteExperience(id);
    }
    //修改经历
    @PutMapping("/experience/{id}")
    @Operation(summary = "更新律师经历")
    public Result<Object> updateExperience(@PathVariable Integer id, @RequestBody LawyerExperienceCreateDTO createDTO) {
        return lawyerExperienceService.updateExperience(id, createDTO);
    }

    /**
     * 注销律师身份
     */
    @DeleteMapping("/cancel")
    @Operation(summary = "注销律师身份")
    public Result<Void> cancelLawyer(@RequestBody LawyerCancelDTO cancelDTO) {
        return lawyerDetailService.cancelLawyer(cancelDTO);
    }
}

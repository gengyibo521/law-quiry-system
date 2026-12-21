package com.gengyibo.lawsystem.controller.lawyer;

import com.gengyibo.lawsystem.common.Result;

import com.gengyibo.lawsystem.dto.application.LawyerApplicationCreateDTO;
import com.gengyibo.lawsystem.dto.application.LawyerApplicationRecordDTO;
import com.gengyibo.lawsystem.entity.Application.LawyerApplication;
import com.gengyibo.lawsystem.service.LawyerApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/lawyer-application")
@Tag(name = "律师申请")
public class LawyerApplicationController {

    @Autowired
    private LawyerApplicationService lawyerApplicationService;

    @PostMapping
    @Operation(summary = "提交律师申请")
    public Result<Long> submitApplication(@RequestBody LawyerApplicationCreateDTO createDTO) {
        return lawyerApplicationService.submitApplication(createDTO);
    }

    @GetMapping("/records")
    @Operation(summary = "获取律师申请记录")

    public Result<List<LawyerApplicationRecordDTO>> getApplicationRecords(@RequestParam Long userId) {
        return lawyerApplicationService.getApplicationRecords(userId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取律师申请详情")
    public Result<LawyerApplication> getApplicationDetail(@PathVariable Long id) {
        return lawyerApplicationService.getApplicationDetail(id);
    }

    @PutMapping
    @Operation(summary = "编辑律师申请")
    public Result<Void> editApplication(@RequestBody LawyerApplicationCreateDTO createDTO) {
        return lawyerApplicationService.editApplication(createDTO);
    }
    @PutMapping("/accept")
    @Operation(summary = "接受律师资格")
    public Result<String> acceptQualification(@RequestParam Long userId) {
        return lawyerApplicationService.acceptLawyerQualification(userId);
    }

    @PutMapping("/cancel")
    @Operation(summary = "取消律师申请")
    public Result<String> cancelApplication(@RequestParam Long userId) {
        return lawyerApplicationService.cancelApplication(userId);
    }
}

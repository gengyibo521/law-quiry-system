package com.gengyibo.lawsystem.controller.user;



import com.gengyibo.lawsystem.common.Result;

import com.gengyibo.lawsystem.dto.firstPage.UserConsultApplyDto;
import com.gengyibo.lawsystem.dto.lawerDto.GetAppliesByDTO;
import com.gengyibo.lawsystem.entity.humanEntity.UserConsultApply;
import com.gengyibo.lawsystem.service.UserConsultApplyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/consult")
@Tag(name = "用户咨询申请")
public class UserConsultApplyController {

    @Autowired
    private UserConsultApplyService userConsultApplyService;

    @PostMapping
    @Operation(summary = "提交新的咨询申请")
    public Result<Long> submitApply(@RequestBody UserConsultApplyDto apply) {
        return userConsultApplyService.submitApply(apply);
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询咨询申请详情")
    public Result<UserConsultApplyDto> getApplyDetail(@PathVariable Long id) {
        return userConsultApplyService.getApplyDetail(id);
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "根据用户 ID 查询咨询申请的列表")
    public Result<List<UserConsultApplyDto>> getAppliesByUserId(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "false") Boolean isPublic) {
        return userConsultApplyService.getAppliesByUserId(userId, isPublic);
    }

    @GetMapping("/lawyer/{lawyerId}")
    @Operation(summary = "根据律师ID查询咨询申请列表")
    public Result<List<UserConsultApplyDto>> getAppliesByLawyerId(@PathVariable Integer lawyerId) {
        return userConsultApplyService.getAppliesByLawyerId(lawyerId);
    }
    //todo 根据条件查询咨询申请列表
    @GetMapping("/searchByDto")
    @Operation(summary = "根据条件查询咨询申请列表，律师和用户都可以查询")
    public Result<List<UserConsultApplyDto>> getAppliesByDto( GetAppliesByDTO dto) {
        return userConsultApplyService.getAppliesByDto(dto);
    }

    @PutMapping("/response/{id}")
    @Operation(summary = "律师回复咨询申请")
    public Result<Void> respondApply(@PathVariable Long id, @RequestParam String responseContent) {
        return userConsultApplyService.respondApply(id, responseContent);
    }

    @PutMapping("/resolved/{id}")
    @Operation(summary = "更新问题解决状态")
    public Result<Void> updateResolvedStatus(@PathVariable Long id, @RequestParam Integer isResolved) {
        return userConsultApplyService.updateResolvedStatus(id, isResolved);
    }

    @PutMapping("/update")
    @Operation(summary = "修改咨询申请")
    public Result<Void> updateApply(@RequestBody UserConsultApplyDto apply) {
        return userConsultApplyService.updateApply(apply);
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "根据ID删除咨询申请")
    public Result<Void> deleteApply(@PathVariable Long id) {
        return userConsultApplyService.deleteApply(id);
    }

    @GetMapping("/public")
    @Operation(summary = "获取公共咨询申请列表")
    public Result<List<UserConsultApplyDto>> getPublicApplies(@RequestParam(defaultValue = "1") Integer pageNum, @RequestParam(defaultValue = "10") Integer pageSize) {
        return userConsultApplyService.getPublicApplies(pageNum, pageSize);
    }

    @PutMapping("/cancel")
    @Operation(summary = "拒绝律师接口")
    public Result<String> rejectApply(@RequestBody UserConsultApplyDto apply) {
        return userConsultApplyService.rejectApply(apply);
    }

    //取消咨询申请
    @PutMapping("/cancel/{id}")
    @Operation(summary = "取消咨询申请")
    public Result<String> cancelApply(@PathVariable Long id) {
        return userConsultApplyService.cancelApply(id);
    }

}

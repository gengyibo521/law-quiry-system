package com.gengyibo.lawsystem.controller.lawyer;

import com.gengyibo.lawsystem.common.Result;
import com.gengyibo.lawsystem.dto.firstPage.LawyerCasesDto;
import com.gengyibo.lawsystem.service.LawyerCasesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 律师案例管理控制器
 */
@RestController
@RequestMapping("/api/v1")
@Tag(name = "律师案例管理", description = "律师案例的新增、修改、删除、查询接口")
public class LawyerCasesController {

    @Autowired
    private LawyerCasesService lawyerCasesService;

    /**
     * 获取律师案例列表（支持分页和搜索）
     * @param lawyerCasesDto 查询参数
     * @return 律师案例列表
     */
    @GetMapping("/lawyerCase/list")
    @Operation(summary = "分页获取律师案例列表", description = "支持分页查询和条件搜索所有律师案例信息")
    public Result<List<LawyerCasesDto>> getLawyerCasesList(LawyerCasesDto lawyerCasesDto) {
        List<LawyerCasesDto> casesList = lawyerCasesService.getLawyerCasesList(lawyerCasesDto);
        return Result.success(casesList);
    }

    /**
     * 新增律师案例
     * @param lawyerCasesDto 律师案例数据
     * @return 操作结果
     */
    @PostMapping("/lawyerCase/add")
    @Operation(summary = "新增律师案例", description = "添加新的律师案例信息")
    public Result<?> addLawyerCase(
            @Parameter(description = "律师案例信息", required = true)
            @RequestBody LawyerCasesDto lawyerCasesDto) {
        lawyerCasesService.addLawyerCase(lawyerCasesDto);
        return Result.success("添加成功");
    }

    /**
     * 修改律师案例
     * @param lawyerCasesDto 律师案例数据
     * @return 操作结果
     */
    @PutMapping("/lawyerCase/update")
    @Operation(summary = "修改律师案例", description = "根据传入信息更新律师案例")
    public Result<?> updateLawyerCase(
            @Parameter(description = "待修改的律师案例信息", required = true)
            @RequestBody LawyerCasesDto lawyerCasesDto) {
        lawyerCasesService.updateLawyerCase(lawyerCasesDto);
        return Result.success("修改成功");
    }

    /**
     * 根据ID查看律师案例详情
     * @param id 案例ID
     * @return 律师案例详情
     */
    @GetMapping("/lawyerCase/{id}")
    @Operation(summary = "根据ID查询律师案例详情", description = "通过案例ID获取详细信息")
    public Result<LawyerCasesDto> getLawyerCaseById(
            @Parameter(description = "案例ID", required = true, example = "1")
            @PathVariable Long id) {
        LawyerCasesDto lawyerCase = lawyerCasesService.getLawyerCaseById(id);
        return Result.success(lawyerCase);
    }

    /**
     * 删除律师案例
     * @param id 案例ID
     * @return 操作结果
     */
    @DeleteMapping("/lawyerCase/delete/{id}")
    @Operation(summary = "删除律师案例", description = "根据案例ID删除对应信息")
    public Result<?> deleteLawyerCase(
            @Parameter(description = "案例ID", required = true, example = "1")
            @PathVariable Long id) {
        lawyerCasesService.deleteLawyerCase(id);
        return Result.success("删除成功");
    }

}

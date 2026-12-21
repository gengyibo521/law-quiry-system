package com.gengyibo.lawsystem.dto.lawerDto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.List;

@Data
@Schema(description = "批量查询律师详情信息")
public class BatchQueryDTO {
    @Schema(description = "律师ID列表")
    private List<Integer> ids;
}

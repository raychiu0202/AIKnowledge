package cn.iocoder.aios.module.document.controller.admin.classify.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@Schema(description = "管理后台 - 批量分级 Request VO")
@Data
public class ClassifyBatchReqVO {

    @Schema(description = "文档ID列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "文档ID列表不能为空")
    private List<Long> documentIds;

    @Schema(description = "密级等级", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "密级等级不能为空")
    private Integer secretLevel;

}

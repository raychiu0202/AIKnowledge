package cn.iocoder.aios.module.document.controller.admin.classify.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;

@Schema(description = "管理后台 - 分级标注 Request VO")
@Data
public class ClassifyApplyReqVO {

    @Schema(description = "文档ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "文档ID不能为空")
    private Long documentId;

    @Schema(description = "密级等级", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "密级等级不能为空")
    private Integer secretLevel;

    @Schema(description = "备注")
    private String remark;

}

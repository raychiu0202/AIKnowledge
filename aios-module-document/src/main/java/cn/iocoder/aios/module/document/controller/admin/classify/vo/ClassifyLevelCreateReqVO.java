package cn.iocoder.aios.module.document.controller.admin.classify.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "管理后台 - 分级标准创建 Request VO")
@Data
public class ClassifyLevelCreateReqVO {

    @Schema(description = "等级名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "等级名称不能为空")
    private String name;

    @Schema(description = "等级数值", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "等级数值不能为空")
    private Integer level;

    @Schema(description = "颜色代码")
    private String color;

    @Schema(description = "等级描述")
    private String description;

    @Schema(description = "保护措施摘要（JSON数组）")
    private String protectionMeasures;

    @Schema(description = "状态（0启用 1停用）")
    private Integer status;

    @Schema(description = "排序")
    private Integer sort;

}

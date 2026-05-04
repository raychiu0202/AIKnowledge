package cn.iocoder.aios.module.document.controller.admin.classify.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "管理后台 - 分类规则创建 Request VO")
@Data
public class ClassifyRuleCreateReqVO {

    @Schema(description = "规则名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "规则名称不能为空")
    private String name;

    @Schema(description = "规则类型（1-关键词 2-正则 3-扩展名 4-分类继承 5-数据分类）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "规则类型不能为空")
    private Integer type;

    @Schema(description = "匹配条件", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "匹配条件不能为空")
    private String matchCondition;

    @Schema(description = "建议密级等级", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "建议密级等级不能为空")
    private Integer suggestLevel;

    @Schema(description = "关联分类ID")
    private Long categoryId;

    @Schema(description = "关联数据分类ID（合规维度）")
    private Long dataCategoryId;

    @Schema(description = "优先级")
    private Integer priority;

    @Schema(description = "是否启用")
    private Boolean enabled;

    @Schema(description = "规则描述")
    private String description;

}

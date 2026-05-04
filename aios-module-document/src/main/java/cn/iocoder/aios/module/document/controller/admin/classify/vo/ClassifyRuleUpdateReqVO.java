package cn.iocoder.aios.module.document.controller.admin.classify.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;

@Schema(description = "管理后台 - 分类规则更新 Request VO")
@Data
public class ClassifyRuleUpdateReqVO {

    @Schema(description = "规则ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "ID不能为空")
    private Long id;

    @Schema(description = "规则名称")
    private String name;

    @Schema(description = "匹配条件")
    private String matchCondition;

    @Schema(description = "建议密级等级")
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

package cn.iocoder.aios.module.document.controller.admin.classify.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 分类规则 Response VO")
@Data
public class ClassifyRuleRespVO {

    @Schema(description = "规则ID")
    private Long id;

    @Schema(description = "规则名称")
    private String name;

    @Schema(description = "规则类型（1-关键词 2-正则 3-扩展名 4-分类继承 5-数据分类）")
    private Integer type;

    @Schema(description = "匹配条件")
    private String matchCondition;

    @Schema(description = "建议密级等级")
    private Integer suggestLevel;

    @Schema(description = "建议密级名称")
    private String suggestLevelName;

    @Schema(description = "关联分类ID")
    private Long categoryId;

    @Schema(description = "关联分类名称")
    private String categoryName;

    @Schema(description = "关联数据分类ID（合规维度）")
    private Long dataCategoryId;

    @Schema(description = "关联数据分类名称")
    private String dataCategoryName;

    @Schema(description = "优先级")
    private Integer priority;

    @Schema(description = "状态（0启用 1停用）")
    private Integer status;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}

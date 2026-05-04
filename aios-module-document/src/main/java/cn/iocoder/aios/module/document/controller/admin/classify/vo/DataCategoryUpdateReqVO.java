package cn.iocoder.aios.module.document.controller.admin.classify.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;

@Schema(description = "管理后台 - 数据分类更新 Request VO")
@Data
public class DataCategoryUpdateReqVO {

    @Schema(description = "数据分类ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "ID不能为空")
    private Long id;

    @Schema(description = "分类名称")
    private String name;

    @Schema(description = "分类描述")
    private String description;

    @Schema(description = "默认建议密级等级（1-公开 2-内部 3-敏感 4-重要 5-核心）")
    private Integer defaultSecretLevel;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态（0启用 1停用）")
    private Integer status;

}

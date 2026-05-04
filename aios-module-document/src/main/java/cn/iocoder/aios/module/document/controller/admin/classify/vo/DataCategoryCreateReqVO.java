package cn.iocoder.aios.module.document.controller.admin.classify.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

@Schema(description = "管理后台 - 数据分类创建 Request VO")
@Data
public class DataCategoryCreateReqVO {

    @Schema(description = "分类名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "分类名称不能为空")
    private String name;

    @Schema(description = "分类编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "分类编码不能为空")
    private String code;

    @Schema(description = "父分类ID（0为顶级）")
    private Long parentId;

    @Schema(description = "分类描述")
    private String description;

    @Schema(description = "默认建议密级等级（1-公开 2-内部 3-敏感 4-重要 5-核心）")
    private Integer defaultSecretLevel;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态（0启用 1停用）")
    private Integer status;

}

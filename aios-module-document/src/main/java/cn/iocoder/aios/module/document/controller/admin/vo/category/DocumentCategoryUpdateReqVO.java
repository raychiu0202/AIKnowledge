package cn.iocoder.aios.module.document.controller.admin.vo.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "管理后台 - 文档分类更新 Request VO")
@Data
public class DocumentCategoryUpdateReqVO {

    @Schema(description = "分类ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "分类ID不能为空")
    private Long id;

    @Schema(description = "分类名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "技术文档")
    @NotBlank(message = "分类名称不能为空")
    private String name;

    @Schema(description = "父分类ID（0表示根分类）", example = "0")
    private Long parentId;

    @Schema(description = "排序", example = "0")
    private Integer sort;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "状态（0正常 1停用）", example = "0")
    private Integer status;

}

package cn.iocoder.aios.module.document.controller.admin.vo.tag;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "管理后台 - 文档标签更新 Request VO")
@Data
public class DocumentTagUpdateReqVO {

    @Schema(description = "标签ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "标签ID不能为空")
    private Long id;

    @Schema(description = "标签名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "重要")
    @NotBlank(message = "标签名称不能为空")
    private String name;

    @Schema(description = "标签颜色", example = "#1890ff")
    private String color;

    @Schema(description = "排序", example = "0")
    private Integer sort;

    @Schema(description = "状态（0正常 1停用）", example = "0")
    private Integer status;

}

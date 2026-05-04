package cn.iocoder.aios.module.document.controller.admin.vo.document;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@Schema(description = "管理后台 - 文档创建 Request VO")
@Data
public class DocumentCreateReqVO {

    @Schema(description = "文档标题", requiredMode = Schema.RequiredMode.REQUIRED, example = "系统设计文档")
    @NotBlank(message = "文档标题不能为空")
    private String title;

    @Schema(description = "文档内容")
    private String content;

    @Schema(description = "摘要")
    private String summary;

    @Schema(description = "分类ID", example = "1")
    private Long categoryId;

    @Schema(description = "密级等级（1-公开 2-内部 3-敏感 4-重要 5-核心）", example = "1")
    private Integer secretLevel;

    @Schema(description = "数据分类ID（合规维度）", example = "1")
    private Long dataCategoryId;

    @Schema(description = "文件路径")
    private String filePath;

    @Schema(description = "原始文件名")
    private String fileName;

    @Schema(description = "文件大小（字节）")
    private Long fileSize;

    @Schema(description = "文件类型")
    private String fileType;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "关联标签ID列表（已有标签）")
    private List<Long> tagIds;

    @Schema(description = "新标签名称列表（上传时用户自由输入的新标签，系统自动创建）")
    private List<String> tagNames;

}

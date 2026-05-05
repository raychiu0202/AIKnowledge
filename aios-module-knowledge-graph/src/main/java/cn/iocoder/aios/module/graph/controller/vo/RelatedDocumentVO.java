package cn.iocoder.aios.module.graph.controller.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "相关文档 VO")
@Data
public class RelatedDocumentVO {

    @Schema(description = "文档ID（document.id）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long docId;

    @Schema(description = "文档标题", requiredMode = Schema.RequiredMode.REQUIRED, example = "安全配置指南")
    private String title;

    @Schema(description = "相关度分数（0-1）", requiredMode = Schema.RequiredMode.REQUIRED, example = "0.85")
    private Double relevanceScore;

    @Schema(description = "关系类型", example = "SIMILAR_TO")
    private String relationType;

    @Schema(description = "关系中文标签", example = "内容相似")
    private String relationLabel;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "摘要")
    private String summary;

    @Schema(description = "描述")
    private String description;

}

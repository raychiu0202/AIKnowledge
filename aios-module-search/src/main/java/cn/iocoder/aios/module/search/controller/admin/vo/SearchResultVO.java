package cn.iocoder.aios.module.search.controller.admin.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "搜索结果 Response VO")
@Data
public class SearchResultVO {

    @Schema(description = "文档ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1001")
    private Long docId;

    @Schema(description = "标题", requiredMode = Schema.RequiredMode.REQUIRED, example = "系统性能优化指南")
    private String title;

    @Schema(description = "内容", requiredMode = Schema.RequiredMode.REQUIRED, example = "本文档介绍了系统性能优化的方法和技巧...")
    private String content;

    @Schema(description = "高亮内容", example = "<em>性能优化</em>的方法和技巧")
    private String highlight;

    @Schema(description = "分类名称", example = "技术文档")
    private String categoryName;

    @Schema(description = "标签列表", example = "[\"优化\", \"性能\"]")
    private String[] tags;

    @Schema(description = "密级", example = "1")
    private Integer secretLevel;

    @Schema(description = "上传时间", example = "2026-04-25 10:00:00")
    private LocalDateTime uploadTime;

    @Schema(description = "评分", example = "0.95")
    private Double score;

    @Schema(description = "相似度", example = "0.92")
    private Double similarity;

}

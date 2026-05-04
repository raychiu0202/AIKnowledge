package cn.iocoder.aios.module.document.controller.admin.vo.document;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 文档 Response VO")
@Data
public class DocumentRespVO {

    @Schema(description = "文档ID", example = "1")
    private Long id;

    @Schema(description = "文档标题", example = "系统设计文档")
    private String title;

    @Schema(description = "文档内容")
    private String content;

    @Schema(description = "摘要")
    private String summary;

    @Schema(description = "分类ID", example = "1")
    private Long categoryId;

    @Schema(description = "分类名称", example = "技术文档")
    private String categoryName;

    @Schema(description = "密级等级", example = "1")
    private Integer secretLevel;

    @Schema(description = "密级等级名称", example = "公开")
    private String secretLevelName;

    @Schema(description = "数据分类ID（合规维度）")
    private Long dataCategoryId;

    @Schema(description = "数据分类名称")
    private String dataCategoryName;

    @Schema(description = "文件路径")
    private String filePath;

    @Schema(description = "原始文件名")
    private String fileName;

    @Schema(description = "文件大小（字节）", example = "1024000")
    private Long fileSize;

    @Schema(description = "文件类型", example = "pdf")
    private String fileType;

    @Schema(description = "当前版本号", example = "1")
    private Integer version;

    @Schema(description = "状态", example = "1")
    private Integer status;

    @Schema(description = "浏览次数", example = "100")
    private Integer viewCount;

    @Schema(description = "下载次数", example = "50")
    private Integer downloadCount;

    @Schema(description = "发布时间")
    private LocalDateTime publishTime;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "关联标签列表")
    private List<TagSimpleVO> tags;

    @Schema(description = "向量化状态（none/completed/processing/failed）")
    private String vectorizationStatus;

    /**
     * 标签简单信息
     */
    @Data
    public static class TagSimpleVO {
        private Long id;
        private String name;
        private String color;
    }

}

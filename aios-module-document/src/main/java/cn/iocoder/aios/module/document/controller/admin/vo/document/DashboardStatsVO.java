package cn.iocoder.aios.module.document.controller.admin.vo.document;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "管理后台 - 文档统计 VO")
public class DashboardStatsVO {

    @Schema(description = "文档总数")
    private Long totalDocs;

    @Schema(description = "已发布文档数")
    private Long publishedDocs;

    @Schema(description = "草稿文档数")
    private Long draftDocs;

    @Schema(description = "本月新增文档数")
    private Long monthlyNewDocs;

    @Schema(description = "存储总量（字节）")
    private Long totalStorage;
}

package cn.iocoder.aios.module.document.controller.admin.classify.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 分级统计 Response VO")
@Data
public class ClassifyStatsRespVO {

    @Schema(description = "公开文档数")
    private Long publicCount;

    @Schema(description = "内部文档数")
    private Long internalCount;

    @Schema(description = "敏感文档数")
    private Long sensitiveCount;

    @Schema(description = "重要文档数")
    private Long importantCount;

    @Schema(description = "核心文档数")
    private Long coreCount;

    @Schema(description = "未分级文档数")
    private Long unclassifiedCount;

    @Schema(description = "今日操作数")
    private Long todayOperationCount;

}

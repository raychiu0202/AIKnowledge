package cn.iocoder.aios.module.search.controller.admin.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "搜索历史 Response VO")
@Data
public class SearchHistoryVO {

    @Schema(description = "历史ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "搜索关键词", requiredMode = Schema.RequiredMode.REQUIRED, example = "性能优化")
    private String keyword;

    @Schema(description = "搜索类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "mixed")
    private String searchType;

    @Schema(description = "结果数量", example = "60")
    private Integer resultCount;

    @Schema(description = "搜索时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime searchTime;

}

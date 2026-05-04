package cn.iocoder.aios.module.search.controller.admin.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "智能搜索 Response VO")
@Data
public class SmartSearchRespVO {

    @Schema(description = "AI 回答内容")
    private String aiAnswer;

    @Schema(description = "引用来源（文档标题列表）")
    private List<String> aiSources;

    @Schema(description = "关键词搜索结果")
    private List<SearchResultVO> documents;

    @Schema(description = "文档总数")
    private Long total;

}

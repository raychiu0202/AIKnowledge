package cn.iocoder.aios.module.search.controller.admin.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.util.List;

@Schema(description = "搜索 Request VO")
@Data
public class SearchReqVO {

    @Schema(description = "关键词", example = "性能优化")
    private String keyword;

    @Schema(description = "语义查询", example = "如何提高系统性能")
    private String query;

    @Schema(description = "分类ID列表", example = "[10, 11]")
    private List<Long> categoryIds;

    @Schema(description = "标签列表", example = "[\"优化\", \"性能\"]")
    private List<String> tags;

    @Schema(description = "密级", example = "1")
    private Integer secretLevel;

    @Schema(description = "混合搜索权重", example = "0.7")
    private Double alpha;

    @Schema(description = "页码", example = "1")
    private Integer pageNum = 1;

    @Schema(description = "每页大小", example = "20")
    private Integer pageSize = 20;

}

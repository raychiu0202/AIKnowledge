package cn.iocoder.aios.module.document.controller.admin.classify.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 分级标准 Response VO")
@Data
public class ClassifyLevelRespVO {

    @Schema(description = "分级标准ID")
    private Long id;

    @Schema(description = "等级名称")
    private String name;

    @Schema(description = "等级数值")
    private Integer level;

    @Schema(description = "颜色代码")
    private String color;

    @Schema(description = "等级描述")
    private String description;

    @Schema(description = "保护措施摘要（JSON数组）")
    private String protectionMeasures;

    @Schema(description = "状态（0启用 1停用）")
    private Integer status;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}

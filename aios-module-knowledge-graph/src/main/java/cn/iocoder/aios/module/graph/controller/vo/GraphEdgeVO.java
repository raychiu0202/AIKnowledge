package cn.iocoder.aios.module.graph.controller.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "图谱边 VO")
@Data
public class GraphEdgeVO {

    @Schema(description = "起始节点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1001")
    private Long source;

    @Schema(description = "目标节点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "2001")
    private Long target;

    @Schema(description = "关系类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "REFERENCES")
    private String relationType;

    @Schema(description = "关系名称（动作描述）", example = "引用了")
    private String relationName;

    @Schema(description = "关系权重", example = "85.50")
    private BigDecimal weight;

    @Schema(description = "扩展属性")
    private Object properties;

}

package cn.iocoder.aios.module.graph.controller.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "图谱边 VO")
@Data
public class GraphEdgeVO {

    @Schema(description = "源节点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1001")
    private String source;

    @Schema(description = "目标节点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "2001")
    private String target;

    @Schema(description = "边标签", requiredMode = Schema.RequiredMode.REQUIRED, example = "REFERENCES")
    private String label;

    @Schema(description = "边属性", example = "{\"page\": 10}")
    private Object properties;

}

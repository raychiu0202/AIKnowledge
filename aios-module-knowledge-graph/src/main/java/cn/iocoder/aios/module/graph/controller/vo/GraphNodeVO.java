package cn.iocoder.aios.module.graph.controller.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "图谱节点 VO")
@Data
public class GraphNodeVO {

    @Schema(description = "节点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1001")
    private String id;

    @Schema(description = "节点标签", requiredMode = Schema.RequiredMode.REQUIRED, example = "Document")
    private String label;

    @Schema(description = "节点名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "产品 X 配置指南")
    private String name;

    @Schema(description = "节点属性", example = "{\"docId\": 1001, \"type\": \"pdf\"}")
    private Object properties;

    @Schema(description = "评分", example = "0.95")
    private Double score;

}

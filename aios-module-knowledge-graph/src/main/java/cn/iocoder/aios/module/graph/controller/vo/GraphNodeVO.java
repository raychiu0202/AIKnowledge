package cn.iocoder.aios.module.graph.controller.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "图谱节点 VO")
@Data
public class GraphNodeVO {

    @Schema(description = "节点ID（ak_graph_node.id）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1001")
    private Long id;

    @Schema(description = "实体类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "DOCUMENT")
    private String entityType;

    @Schema(description = "来源实体ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "5001")
    private Long entityId;

    @Schema(description = "节点名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "安全配置指南")
    private String name;

    @Schema(description = "节点描述")
    private String description;

    @Schema(description = "扩展属性")
    private Object properties;

    @Schema(description = "显示颜色（前端渲染用）", example = "#409EFF")
    private String color;

    @Schema(description = "关联节点数量")
    private Integer relationCount;

}

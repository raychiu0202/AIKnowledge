package cn.iocoder.aios.module.graph.controller.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "图谱可视化 Response VO")
@Data
public class GraphVisualizationVO {

    @Schema(description = "节点列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<GraphNodeVO> nodes;

    @Schema(description = "边列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<GraphEdgeVO> edges;

}

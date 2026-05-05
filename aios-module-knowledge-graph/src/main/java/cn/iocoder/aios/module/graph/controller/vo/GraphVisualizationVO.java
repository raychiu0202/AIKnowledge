package cn.iocoder.aios.module.graph.controller.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Schema(description = "图谱可视化 Response VO")
@Data
public class GraphVisualizationVO {

    @Schema(description = "节点列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<GraphNodeVO> nodes;

    @Schema(description = "边列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<GraphEdgeVO> edges;

    @Schema(description = "统计信息")
    private Stats stats;

    @Data
    public static class Stats {

        @Schema(description = "节点总数")
        private Integer totalNodes;

        @Schema(description = "关系总数")
        private Integer totalEdges;

        @Schema(description = "各类型节点数量")
        private Map<String, Integer> nodeTypeCounts;

    }

}

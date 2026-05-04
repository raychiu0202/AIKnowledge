package cn.iocoder.aios.module.document.controller.admin.vo.document;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "管理后台 - 分布统计项 VO")
public class DashboardDistributionVO {

    @Schema(description = "名称")
    private String name;

    @Schema(description = "数量")
    private Long count;

    public DashboardDistributionVO() {}

    public DashboardDistributionVO(String name, Long count) {
        this.name = name;
        this.count = count;
    }
}

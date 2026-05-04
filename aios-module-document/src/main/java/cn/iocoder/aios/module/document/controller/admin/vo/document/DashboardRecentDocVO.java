package cn.iocoder.aios.module.document.controller.admin.vo.document;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "管理后台 - 最近文档 VO")
public class DashboardRecentDocVO {

    @Schema(description = "文档ID")
    private Long id;

    @Schema(description = "文档标题")
    private String title;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "文件名")
    private String fileName;

    @Schema(description = "密级名称")
    private String secretLevelName;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}

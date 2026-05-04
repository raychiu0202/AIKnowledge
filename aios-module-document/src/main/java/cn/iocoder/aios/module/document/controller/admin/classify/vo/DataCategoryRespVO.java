package cn.iocoder.aios.module.document.controller.admin.classify.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 数据分类 Response VO")
@Data
public class DataCategoryRespVO {

    @Schema(description = "数据分类ID")
    private Long id;

    @Schema(description = "分类名称")
    private String name;

    @Schema(description = "分类编码")
    private String code;

    @Schema(description = "父分类ID")
    private Long parentId;

    @Schema(description = "分类描述")
    private String description;

    @Schema(description = "默认建议密级等级")
    private Integer defaultSecretLevel;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态（0启用 1停用）")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}

package cn.iocoder.aios.module.document.controller.admin.vo.document;

import cn.iocoder.aios.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.aios.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 文档分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class DocumentPageReqVO extends PageParam {

    @Schema(description = "文档标题", example = "系统设计")
    private String title;

    @Schema(description = "分类ID", example = "1")
    private Long categoryId;

    @Schema(description = "状态", example = "1")
    private Integer status;

    @Schema(description = "标签ID", example = "1")
    private Long tagId;

    @Schema(description = "密级等级", example = "1")
    private Integer secretLevel;

    @Schema(description = "数据分类ID（合规维度）", example = "1")
    private Long dataCategoryId;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

    @Schema(description = "用户最高可访问密级（由拦截器自动设置）", hidden = true)
    private Integer maxSecretLevel;

}

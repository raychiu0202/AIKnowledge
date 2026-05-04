package cn.iocoder.aios.module.document.controller.admin.classify.vo;

import cn.iocoder.aios.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.aios.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 审计日志分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class ClassifyAuditPageReqVO extends PageParam {

    @Schema(description = "操作类型")
    private String action;

    @Schema(description = "操作用户名")
    private String userName;

    @Schema(description = "文档标题")
    private String documentTitle;

    @Schema(description = "开始时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime beginTime;

    @Schema(description = "结束时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime endTime;

}

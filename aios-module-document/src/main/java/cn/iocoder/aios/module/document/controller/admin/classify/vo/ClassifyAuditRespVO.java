package cn.iocoder.aios.module.document.controller.admin.classify.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 审计日志 Response VO")
@Data
public class ClassifyAuditRespVO {

    @Schema(description = "审计ID")
    private Long id;

    @Schema(description = "操作类型")
    private String action;

    @Schema(description = "操作用户ID")
    private Long userId;

    @Schema(description = "操作用户名")
    private String userName;

    @Schema(description = "目标文档ID")
    private Long documentId;

    @Schema(description = "文档标题")
    private String documentTitle;

    @Schema(description = "变更前等级")
    private Integer oldLevel;

    @Schema(description = "变更前等级名称")
    private String oldLevelName;

    @Schema(description = "变更后等级")
    private Integer newLevel;

    @Schema(description = "变更后等级名称")
    private String newLevelName;

    @Schema(description = "操作详情")
    private String detail;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "审批状态：0-无需审批 1-待审批 2-已通过 3-已拒绝")
    private Integer approveStatus;

    @Schema(description = "审批人ID")
    private Long approveUserId;

    @Schema(description = "审批人姓名")
    private String approveUserName;

    @Schema(description = "审批时间")
    private LocalDateTime approveTime;

    @Schema(description = "审批备注")
    private String approveRemark;

}

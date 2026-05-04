package cn.iocoder.aios.module.document.dal.dataobject.classify;

import cn.iocoder.aios.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 分类分级审计日志 DO
 */
@TableName("ak_classify_audit")
@KeySequence("ak_classify_audit_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClassifyAuditDO extends BaseDO {

    /**
     * 审计ID
     */
    private Long id;

    /**
     * 操作类型
     */
    private String action;

    /**
     * 操作用户ID
     */
    private Long userId;

    /**
     * 操作用户名
     */
    private String userName;

    /**
     * 目标文档ID
     */
    private Long documentId;

    /**
     * 文档标题
     */
    private String documentTitle;

    /**
     * 变更前等级
     */
    private Integer oldLevel;

    /**
     * 变更后等级
     */
    private Integer newLevel;

    /**
     * 操作详情（JSON）
     */
    private String detail;

    /**
     * 审批状态：0-无需审批 1-待审批 2-已通过 3-已拒绝
     */
    private Integer approveStatus;

    /**
     * 审批人ID
     */
    private Long approveUserId;

    /**
     * 审批人姓名
     */
    private String approveUserName;

    /**
     * 审批时间
     */
    private java.time.LocalDateTime approveTime;

    /**
     * 审批备注
     */
    private String approveRemark;

}

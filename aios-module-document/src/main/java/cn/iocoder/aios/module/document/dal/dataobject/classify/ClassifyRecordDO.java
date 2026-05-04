package cn.iocoder.aios.module.document.dal.dataobject.classify;

import cn.iocoder.aios.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 分类分级记录 DO
 */
@TableName("ak_classify_record")
@KeySequence("ak_classify_record_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClassifyRecordDO extends BaseDO {

    /**
     * 记录ID
     */
    private Long id;

    /**
     * 文档ID
     */
    private Long documentId;

    /**
     * 原密级等级
     */
    private Integer oldLevel;

    /**
     * 新密级等级
     */
    private Integer newLevel;

    /**
     * 来源（1-手动标注 2-规则匹配 3-批量操作）
     */
    private Integer source;

    /**
     * 匹配的规则ID
     */
    private Long ruleId;

    /**
     * 备注
     */
    private String remark;

}

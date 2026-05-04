package cn.iocoder.aios.module.document.dal.dataobject.classify;

import cn.iocoder.aios.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 分类规则 DO
 */
@TableName("ak_classify_rule")
@KeySequence("ak_classify_rule_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClassifyRuleDO extends BaseDO {

    /**
     * 规则ID
     */
    private Long id;

    /**
     * 规则名称
     */
    private String name;

    /**
     * 规则类型（1-关键词 2-正则表达式 3-扩展名 4-分类继承 5-数据分类）
     */
    private Integer type;

    /**
     * 匹配条件
     */
    private String matchCondition;

    /**
     * 建议密级等级
     */
    private Integer suggestLevel;

    /**
     * 关联分类ID（用于分类继承规则，关联 document_category）
     */
    private Long categoryId;

    /**
     * 关联数据分类ID（合规维度，关联 ak_data_category）
     */
    private Long dataCategoryId;

    /**
     * 优先级（数值越大优先级越高）
     */
    private Integer priority;

    /**
     * 是否启用
     */
    private Boolean enabled;

    /**
     * 规则描述
     */
    private String description;

}

package cn.iocoder.aios.module.document.dal.dataobject.classify;

import cn.iocoder.aios.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 分级标准 DO
 */
@TableName("ak_classify_level")
@KeySequence("ak_classify_level_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClassifyLevelDO extends BaseDO {

    /**
     * 分级标准ID
     */
    private Long id;

    /**
     * 等级名称
     */
    private String name;

    /**
     * 等级数值（1-公开 2-内部 3-敏感 4-重要 5-核心）
     */
    private Integer level;

    /**
     * 颜色代码
     */
    private String color;

    /**
     * 等级描述
     */
    private String description;

    /**
     * 保护措施摘要（JSON数组）
     */
    private String protectionMeasures;

    /**
     * 状态（0启用 1停用）
     */
    private Integer status;

    /**
     * 排序
     */
    private Integer sort;

}

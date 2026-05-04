package cn.iocoder.aios.module.document.dal.dataobject.classify;

import cn.iocoder.aios.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 数据分类 DO（合规维度 - GB/T 43697-2024）
 *
 * 与 document_category（内容组织分类）不同，本表用于合规意义上的数据分类，
 * 如个人信息类、商业秘密类、经营数据类等。
 */
@TableName("ak_data_category")
@KeySequence("ak_data_category_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DataCategoryDO extends BaseDO {

    /**
     * 数据分类ID
     */
    private Long id;

    /**
     * 分类名称（如：个人信息类、商业秘密类）
     */
    private String name;

    /**
     * 分类编码（如：PERSONAL_INFO、BUSINESS_SECRET）
     */
    private String code;

    /**
     * 父分类ID（0为顶级）
     */
    private Long parentId;

    /**
     * 分类描述
     */
    private String description;

    /**
     * 默认建议密级等级（1-公开 2-内部 3-敏感 4-重要 5-核心）
     */
    private Integer defaultSecretLevel;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 状态（0启用 1停用）
     */
    private Integer status;

}

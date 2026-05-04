package cn.iocoder.aios.module.document.dal.dataobject;

import cn.iocoder.aios.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 文档标签关联 DO
 *
 * @author 芋道源码
 */
@TableName("document_tag_relation")
@KeySequence("document_tag_relation_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentTagRelationDO extends BaseDO {

    /**
     * 关联ID
     */
    private Long id;

    /**
     * 文档ID
     */
    private Long documentId;

    /**
     * 标签ID
     */
    private Long tagId;

}

package cn.iocoder.aios.module.document.dal.mysql;

import cn.iocoder.aios.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.aios.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.aios.module.document.dal.dataobject.DocumentTagRelationDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 文档标签关联 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface DocumentTagRelationMapper extends BaseMapperX<DocumentTagRelationDO> {

    default List<DocumentTagRelationDO> selectListByDocumentId(Long documentId) {
        return selectList(new LambdaQueryWrapperX<DocumentTagRelationDO>()
                .eq(DocumentTagRelationDO::getDocumentId, documentId));
    }

    default List<DocumentTagRelationDO> selectListByTagId(Long tagId) {
        return selectList(new LambdaQueryWrapperX<DocumentTagRelationDO>()
                .eq(DocumentTagRelationDO::getTagId, tagId));
    }

    default void deleteByDocumentId(Long documentId) {
        delete(new LambdaQueryWrapperX<DocumentTagRelationDO>()
                .eq(DocumentTagRelationDO::getDocumentId, documentId));
    }

    default void deleteByTagId(Long tagId) {
        delete(new LambdaQueryWrapperX<DocumentTagRelationDO>()
                .eq(DocumentTagRelationDO::getTagId, tagId));
    }

}

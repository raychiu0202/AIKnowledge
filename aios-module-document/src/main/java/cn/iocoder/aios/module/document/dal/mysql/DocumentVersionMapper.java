package cn.iocoder.aios.module.document.dal.mysql;

import cn.iocoder.aios.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.aios.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.aios.module.document.dal.dataobject.DocumentVersionDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 文档版本 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface DocumentVersionMapper extends BaseMapperX<DocumentVersionDO> {

    default List<DocumentVersionDO> selectListByDocumentId(Long documentId) {
        return selectList(new LambdaQueryWrapperX<DocumentVersionDO>()
                .eq(DocumentVersionDO::getDocumentId, documentId)
                .orderByDesc(DocumentVersionDO::getVersion)
                .orderByDesc(DocumentVersionDO::getCreateTime));
    }

    default DocumentVersionDO selectLatestVersion(Long documentId) {
        return selectOne(new LambdaQueryWrapperX<DocumentVersionDO>()
                .eq(DocumentVersionDO::getDocumentId, documentId)
                .orderByDesc(DocumentVersionDO::getVersion)
                .last("LIMIT 1"));
    }

    default DocumentVersionDO selectByDocumentIdAndVersion(Long documentId, Integer version) {
        return selectOne(new LambdaQueryWrapperX<DocumentVersionDO>()
                .eq(DocumentVersionDO::getDocumentId, documentId)
                .eq(DocumentVersionDO::getVersion, version));
    }

}

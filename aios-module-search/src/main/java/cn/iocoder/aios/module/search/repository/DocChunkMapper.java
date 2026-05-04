package cn.iocoder.aios.module.search.repository;

import cn.iocoder.aios.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.aios.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.aios.module.search.entity.DocChunkDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 文档切片 Mapper
 *
 * @author AI Knowledge Team
 */
@Mapper
public interface DocChunkMapper extends BaseMapperX<DocChunkDO> {

    default List<DocChunkDO> selectByDocId(Long docId) {
        return selectList(new LambdaQueryWrapperX<DocChunkDO>()
                .eq(DocChunkDO::getDocId, docId)
                .orderByAsc(DocChunkDO::getChunkIndex));
    }

    /**
     * 删除文档的所有分块
     */
    default void deleteByDocId(Long docId) {
        delete(new LambdaQueryWrapperX<DocChunkDO>()
                .eq(DocChunkDO::getDocId, docId));
    }

    /**
     * 查询所有已向量化的分块（embedding 非空）
     */
    default List<DocChunkDO> selectWithEmbeddings() {
        return selectList(new LambdaQueryWrapperX<DocChunkDO>()
                .isNotNull(DocChunkDO::getEmbedding));
    }

    /**
     * 统计文档分块数
     */
    default Long countByDocId(Long docId) {
        return selectCount(new LambdaQueryWrapperX<DocChunkDO>()
                .eq(DocChunkDO::getDocId, docId));
    }

}

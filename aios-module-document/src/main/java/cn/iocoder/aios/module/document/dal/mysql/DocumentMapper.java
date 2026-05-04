package cn.iocoder.aios.module.document.dal.mysql;

import cn.iocoder.aios.framework.common.pojo.PageResult;
import cn.iocoder.aios.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.aios.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.aios.module.document.controller.admin.vo.document.DocumentPageReqVO;
import cn.iocoder.aios.module.document.dal.dataobject.DocumentDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 文档 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface DocumentMapper extends BaseMapperX<DocumentDO> {

    default PageResult<DocumentDO> selectPage(DocumentPageReqVO reqVO) {
        LambdaQueryWrapperX<DocumentDO> wrapper = new LambdaQueryWrapperX<DocumentDO>()
                .likeIfPresent(DocumentDO::getTitle, reqVO.getTitle())
                .eqIfPresent(DocumentDO::getCategoryId, reqVO.getCategoryId())
                .eqIfPresent(DocumentDO::getStatus, reqVO.getStatus())
                .eqIfPresent(DocumentDO::getSecretLevel, reqVO.getSecretLevel())
                .eqIfPresent(DocumentDO::getDataCategoryId, reqVO.getDataCategoryId())
                .leIfPresent(DocumentDO::getSecretLevel, reqVO.getMaxSecretLevel())
                .orderByDesc(DocumentDO::getUpdateTime);
        // 如果有标签ID，需要通过关联表查询
        if (reqVO.getTagId() != null) {
            // 这里需要在XML中实现，暂时忽略标签过滤
            return selectPage(reqVO, wrapper);
        }
        return selectPage(reqVO, wrapper);
    }

    default List<DocumentDO> selectListByCategoryId(Long categoryId) {
        return selectList(new LambdaQueryWrapperX<DocumentDO>()
                .eq(DocumentDO::getCategoryId, categoryId)
                .eq(DocumentDO::getStatus, 1)
                .orderByDesc(DocumentDO::getPublishTime));
    }

    default List<DocumentDO> selectListByTagId(Long tagId) {
        // 需要通过关联表查询，需要在XML中实现
        return selectList();
    }

    default List<DocumentDO> selectListByStatus(Integer status) {
        return selectList(new LambdaQueryWrapperX<DocumentDO>()
                .eqIfPresent(DocumentDO::getStatus, status)
                .orderByDesc(DocumentDO::getPublishTime));
    }

    default void incrementViewCount(Long id) {
        DocumentDO document = selectById(id);
        if (document != null) {
            document.setViewCount(document.getViewCount() + 1);
            updateById(document);
        }
    }

    default void incrementDownloadCount(Long id) {
        DocumentDO document = selectById(id);
        if (document != null) {
            document.setDownloadCount(document.getDownloadCount() + 1);
            updateById(document);
        }
    }

    default Long selectCountBySecretLevel(Integer secretLevel) {
        return selectCount(new LambdaQueryWrapperX<DocumentDO>()
                .eqIfPresent(DocumentDO::getSecretLevel, secretLevel));
    }

}

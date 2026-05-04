package cn.iocoder.aios.module.document.dal.mysql;

import cn.iocoder.aios.framework.common.pojo.PageResult;
import cn.iocoder.aios.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.aios.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.aios.module.document.dal.dataobject.DocumentCategoryDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 文档分类 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface DocumentCategoryMapper extends BaseMapperX<DocumentCategoryDO> {

    // selectPage方法暂时简化，避免类型推断问题
    // 后续可以通过创建ReqVO类来实现完整的分页功能

    default List<DocumentCategoryDO> selectList(String name, Long parentId, Integer status) {
        return selectList(new LambdaQueryWrapperX<DocumentCategoryDO>()
                .likeIfPresent(DocumentCategoryDO::getName, name)
                .eqIfPresent(DocumentCategoryDO::getParentId, parentId)
                .eqIfPresent(DocumentCategoryDO::getStatus, status)
                .orderByAsc(DocumentCategoryDO::getSort)
                .orderByDesc(DocumentCategoryDO::getId));
    }

    default List<DocumentCategoryDO> selectListByParentId(Long parentId) {
        return selectList(new LambdaQueryWrapperX<DocumentCategoryDO>()
                .eq(DocumentCategoryDO::getParentId, parentId)
                .eq(DocumentCategoryDO::getStatus, 0)
                .orderByAsc(DocumentCategoryDO::getSort)
                .orderByDesc(DocumentCategoryDO::getId));
    }

    default List<DocumentCategoryDO> selectListByStatus(Integer status) {
        return selectList(new LambdaQueryWrapperX<DocumentCategoryDO>()
                .eq(DocumentCategoryDO::getStatus, status)
                .orderByAsc(DocumentCategoryDO::getSort)
                .orderByDesc(DocumentCategoryDO::getId));
    }

    default DocumentCategoryDO selectByName(String name) {
        return selectOne(new LambdaQueryWrapperX<DocumentCategoryDO>()
                .eq(DocumentCategoryDO::getName, name));
    }

}

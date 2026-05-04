package cn.iocoder.aios.module.document.dal.mysql;

import cn.iocoder.aios.framework.common.pojo.PageResult;
import cn.iocoder.aios.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.aios.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.aios.module.document.dal.dataobject.DocumentTagDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 文档标签 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface DocumentTagMapper extends BaseMapperX<DocumentTagDO> {

    // selectPage方法暂时简化，避免类型推断问题
    // 后续可以通过创建ReqVO类来实现完整的分页功能

    default List<DocumentTagDO> selectList(String name, Integer status) {
        return selectList(new LambdaQueryWrapperX<DocumentTagDO>()
                .likeIfPresent(DocumentTagDO::getName, name)
                .eqIfPresent(DocumentTagDO::getStatus, status)
                .orderByAsc(DocumentTagDO::getSort)
                .orderByDesc(DocumentTagDO::getId));
    }

    default List<DocumentTagDO> selectListByStatus(Integer status) {
        return selectList(new LambdaQueryWrapperX<DocumentTagDO>()
                .eq(DocumentTagDO::getStatus, status)
                .orderByAsc(DocumentTagDO::getSort)
                .orderByDesc(DocumentTagDO::getId));
    }

    default DocumentTagDO selectByName(String name) {
        return selectOne(DocumentTagDO::getName, name);
    }

}

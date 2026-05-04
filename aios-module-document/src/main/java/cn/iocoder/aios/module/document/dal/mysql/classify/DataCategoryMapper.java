package cn.iocoder.aios.module.document.dal.mysql.classify;

import cn.iocoder.aios.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.aios.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.aios.module.document.dal.dataobject.classify.DataCategoryDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface DataCategoryMapper extends BaseMapperX<DataCategoryDO> {

    default List<DataCategoryDO> selectListByStatus(Integer status) {
        return selectList(new LambdaQueryWrapperX<DataCategoryDO>()
                .eqIfPresent(DataCategoryDO::getStatus, status)
                .orderByAsc(DataCategoryDO::getSort));
    }

    default DataCategoryDO selectByCode(String code) {
        return selectOne(new LambdaQueryWrapperX<DataCategoryDO>()
                .eq(DataCategoryDO::getCode, code));
    }

    default List<DataCategoryDO> selectListByParentId(Long parentId) {
        return selectList(new LambdaQueryWrapperX<DataCategoryDO>()
                .eqIfPresent(DataCategoryDO::getParentId, parentId)
                .orderByAsc(DataCategoryDO::getSort));
    }

}

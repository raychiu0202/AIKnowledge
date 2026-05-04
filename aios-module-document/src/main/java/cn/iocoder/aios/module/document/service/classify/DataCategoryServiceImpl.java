package cn.iocoder.aios.module.document.service.classify;

import cn.iocoder.aios.framework.common.util.object.BeanUtils;
import cn.iocoder.aios.module.document.controller.admin.classify.vo.DataCategoryCreateReqVO;
import cn.iocoder.aios.module.document.controller.admin.classify.vo.DataCategoryUpdateReqVO;
import cn.iocoder.aios.module.document.dal.dataobject.classify.DataCategoryDO;
import cn.iocoder.aios.module.document.dal.mysql.classify.DataCategoryMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import java.util.List;

@Service
@Validated
public class DataCategoryServiceImpl implements DataCategoryService {

    @Resource
    private DataCategoryMapper dataCategoryMapper;

    @Override
    public Long createCategory(DataCategoryCreateReqVO createReqVO) {
        validateCodeUnique(null, createReqVO.getCode());
        DataCategoryDO category = BeanUtils.toBean(createReqVO, DataCategoryDO.class);
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        if (category.getStatus() == null) {
            category.setStatus(0);
        }
        if (category.getSort() == null) {
            category.setSort(0);
        }
        dataCategoryMapper.insert(category);
        return category.getId();
    }

    @Override
    public void updateCategory(DataCategoryUpdateReqVO updateReqVO) {
        validateCategoryExists(updateReqVO.getId());
        DataCategoryDO updateObj = BeanUtils.toBean(updateReqVO, DataCategoryDO.class);
        dataCategoryMapper.updateById(updateObj);
    }

    @Override
    public void deleteCategory(Long id) {
        validateCategoryExists(id);
        dataCategoryMapper.deleteById(id);
    }

    @Override
    public DataCategoryDO getCategory(Long id) {
        return dataCategoryMapper.selectById(id);
    }

    @Override
    public List<DataCategoryDO> getCategoryList() {
        return dataCategoryMapper.selectListByStatus(null);
    }

    @Override
    public DataCategoryDO getCategoryByCode(String code) {
        return dataCategoryMapper.selectByCode(code);
    }

    private void validateCategoryExists(Long id) {
        if (dataCategoryMapper.selectById(id) == null) {
            throw new RuntimeException("数据分类不存在");
        }
    }

    private void validateCodeUnique(Long id, String code) {
        DataCategoryDO existing = dataCategoryMapper.selectByCode(code);
        if (existing != null && !existing.getId().equals(id)) {
            throw new RuntimeException("数据分类编码已存在");
        }
    }

}

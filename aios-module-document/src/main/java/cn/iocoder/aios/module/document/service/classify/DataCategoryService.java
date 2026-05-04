package cn.iocoder.aios.module.document.service.classify;

import cn.iocoder.aios.module.document.controller.admin.classify.vo.DataCategoryCreateReqVO;
import cn.iocoder.aios.module.document.controller.admin.classify.vo.DataCategoryUpdateReqVO;
import cn.iocoder.aios.module.document.dal.dataobject.classify.DataCategoryDO;

import java.util.List;

public interface DataCategoryService {

    Long createCategory(DataCategoryCreateReqVO createReqVO);

    void updateCategory(DataCategoryUpdateReqVO updateReqVO);

    void deleteCategory(Long id);

    DataCategoryDO getCategory(Long id);

    List<DataCategoryDO> getCategoryList();

    DataCategoryDO getCategoryByCode(String code);

}

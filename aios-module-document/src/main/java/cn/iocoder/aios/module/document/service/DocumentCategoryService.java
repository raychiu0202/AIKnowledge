package cn.iocoder.aios.module.document.service;

import cn.iocoder.aios.module.document.controller.admin.vo.category.DocumentCategoryCreateReqVO;
import cn.iocoder.aios.module.document.controller.admin.vo.category.DocumentCategoryUpdateReqVO;
import cn.iocoder.aios.module.document.dal.dataobject.DocumentCategoryDO;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 文档分类 Service 接口
 *
 * @author 芋道源码
 */
public interface DocumentCategoryService {

    /**
     * 创建分类
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createCategory(@Valid DocumentCategoryCreateReqVO createReqVO);

    /**
     * 更新分类
     *
     * @param updateReqVO 更新信息
     */
    void updateCategory(@Valid DocumentCategoryUpdateReqVO updateReqVO);

    /**
     * 删除分类
     *
     * @param id 编号
     */
    void deleteCategory(Long id);

    /**
     * 获得分类
     *
     * @param id 编号
     * @return 分类
     */
    DocumentCategoryDO getCategory(Long id);

    /**
     * 获得分类列表
     *
     * @return 分类列表
     */
    List<DocumentCategoryDO> getCategoryList();

    /**
     * 获得分类树形结构
     *
     * @return 分类树形列表
     */
    List<DocumentCategoryDO> getCategoryTree();

}

package cn.iocoder.aios.module.document.service;

import cn.iocoder.aios.module.document.controller.admin.vo.tag.DocumentTagCreateReqVO;
import cn.iocoder.aios.module.document.controller.admin.vo.tag.DocumentTagUpdateReqVO;
import cn.iocoder.aios.module.document.dal.dataobject.DocumentTagDO;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 文档标签 Service 接口
 *
 * @author 芋道源码
 */
public interface DocumentTagService {

    /**
     * 创建标签
     */
    Long createTag(@Valid DocumentTagCreateReqVO createReqVO);

    /**
     * 更新标签
     */
    void updateTag(@Valid DocumentTagUpdateReqVO updateReqVO);

    /**
     * 删除标签
     */
    void deleteTag(Long id);

    /**
     * 获得标签
     */
    DocumentTagDO getTag(Long id);

    /**
     * 获得标签列表（支持按名称和状态筛选）
     */
    List<DocumentTagDO> getTagList(String name, Integer status);

    /**
     * 获得所有正常状态的标签列表
     */
    List<DocumentTagDO> getTagListByStatus(Integer status);

    /**
     * 绑定标签到文档
     */
    void bindTagToDocument(Long documentId, Long tagId);

    /**
     * 取消标签与文档的绑定
     */
    void unbindTagFromDocument(Long documentId, Long tagId);

    /**
     * 获得文档关联的标签列表
     */
    List<DocumentTagDO> getTagsByDocumentId(Long documentId);

    /**
     * 根据名称获取标签，不存在则自动创建
     * 用于上传时用户输入新标签名称的场景
     *
     * @param name 标签名称
     * @return 标签ID
     */
    Long getOrCreateByName(String name);

}

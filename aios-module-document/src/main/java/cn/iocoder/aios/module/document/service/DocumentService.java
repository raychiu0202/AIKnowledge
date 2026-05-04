package cn.iocoder.aios.module.document.service;

import cn.iocoder.aios.framework.common.pojo.PageResult;
import cn.iocoder.aios.module.document.controller.admin.vo.document.DocumentCreateReqVO;
import cn.iocoder.aios.module.document.controller.admin.vo.document.DocumentPageReqVO;
import cn.iocoder.aios.module.document.controller.admin.vo.document.DocumentUpdateReqVO;
import cn.iocoder.aios.module.document.dal.dataobject.DocumentDO;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 文档 Service 接口
 *
 * @author 芋道源码
 */
public interface DocumentService {

    /**
     * 创建文档
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createDocument(@Valid DocumentCreateReqVO createReqVO);

    /**
     * 更新文档
     *
     * @param updateReqVO 更新信息
     */
    void updateDocument(@Valid DocumentUpdateReqVO updateReqVO);

    /**
     * 删除文档
     *
     * @param id 编号
     */
    void deleteDocument(Long id);

    /**
     * 获得文档
     *
     * @param id 编号
     * @return 文档
     */
    DocumentDO getDocument(Long id);

    /**
     * 获得文档分页
     *
     * @param pageReqVO 分页查询
     * @return 文档分页
     */
    PageResult<DocumentDO> getDocumentPage(DocumentPageReqVO pageReqVO);

    /**
     * 增加文档浏览次数
     *
     * @param id 文档ID
     */
    void incrementViewCount(Long id);

    /**
     * 增加文档下载次数
     *
     * @param id 文档ID
     */
    void incrementDownloadCount(Long id);

    /**
     * 上传文档文件
     *
     * @param fileContent 文件内容
     * @param fileName 文件名
     * @param fileType 文件类型
     * @return 文件路径
     * @throws Exception 上传异常
     */
    String uploadDocumentFile(byte[] fileContent, String fileName, String fileType) throws Exception;

    /**
     * 删除文档文件
     *
     * @param filePath 文件路径
     * @throws Exception 删除异常
     */
    void deleteDocumentFile(String filePath) throws Exception;

    /**
     * 获取文档文件内容（用于下载）
     *
     * @param id 文档ID
     * @return 文件内容字节数组
     * @throws Exception 异常
     */
    byte[] getDocumentFileContent(Long id) throws Exception;

    /**
     * 从文件字节流提取纯文本
     *
     * @param fileContent 文件内容字节数组
     * @param fileType 文件类型（扩展名）
     * @return 提取的纯文本
     * @throws java.io.IOException IO异常
     */
    String extractTextFromFile(byte[] fileContent, String fileType) throws java.io.IOException;

}

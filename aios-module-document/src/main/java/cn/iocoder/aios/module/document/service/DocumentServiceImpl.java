package cn.iocoder.aios.module.document.service;

import cn.iocoder.aios.framework.common.pojo.PageResult;
import cn.iocoder.aios.framework.common.util.object.BeanUtils;
import cn.iocoder.aios.module.document.controller.admin.vo.document.DocumentCreateReqVO;
import cn.iocoder.aios.module.document.controller.admin.vo.document.DocumentPageReqVO;
import cn.iocoder.aios.module.document.controller.admin.vo.document.DocumentUpdateReqVO;
import cn.iocoder.aios.module.document.dal.dataobject.DocumentDO;
import cn.iocoder.aios.module.document.dal.dataobject.DocumentTagDO;
import cn.iocoder.aios.module.document.dal.mysql.DocumentMapper;
import cn.iocoder.aios.module.document.enums.ErrorCodeConstants;
import cn.iocoder.aios.module.document.event.DocumentChangeEvent;
import cn.iocoder.aios.module.infra.service.file.FileService;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.hwpf.extractor.WordExtractor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static cn.iocoder.aios.framework.common.exception.util.ServiceExceptionUtil.exception;

/**
 * 文档 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
@Slf4j
public class DocumentServiceImpl implements DocumentService {

    @Resource
    private DocumentMapper documentMapper;

    @Resource
    private FileService fileService;

    @Resource
    private ApplicationEventPublisher eventPublisher;

    @Resource
    private DocumentTagService tagService;

    @Override
    public Long createDocument(DocumentCreateReqVO createReqVO) {
        // 插入
        DocumentDO document = BeanUtils.toBean(createReqVO, DocumentDO.class);
        // 初始化默认值
        document.setViewCount(0);
        document.setDownloadCount(0);
        document.setVersion(1);
        // 如果有文件，异步提取文本内容存入 content 字段
        if (StrUtil.isNotEmpty(document.getFilePath())) {
            try {
                byte[] fileBytes = getDocumentFileContentByPath(document.getFilePath());
                String extractedText = extractTextFromFile(fileBytes, document.getFileType());
                if (StrUtil.isNotEmpty(extractedText)) {
                    document.setContent(extractedText);
                }
            } catch (Exception e) {
                log.warn("文档创建时提取文本内容失败: {}", e.getMessage());
            }
        }
        documentMapper.insert(document);
        // 绑定标签（在发布事件之前，确保 listener 能读到标签）
        try {
            if (createReqVO.getTagNames() != null && !createReqVO.getTagNames().isEmpty()) {
                for (String tagName : createReqVO.getTagNames()) {
                    Long tagId = tagService.getOrCreateByName(tagName);
                    if (tagId != null) {
                        tagService.bindTagToDocument(document.getId(), tagId);
                    }
                }
            }
            if (createReqVO.getTagIds() != null) {
                for (Long tagId : createReqVO.getTagIds()) {
                    tagService.bindTagToDocument(document.getId(), tagId);
                }
            }
        } catch (Exception e) {
            log.warn("文档创建时绑定标签失败: {}", e.getMessage());
        }
        // 发布文档创建事件
        eventPublisher.publishEvent(new DocumentChangeEvent(this, DocumentChangeEvent.ACTION_CREATE, document.getId()));
        // 返回
        return document.getId();
    }

    @Override
    public void updateDocument(DocumentUpdateReqVO updateReqVO) {
        // 校验存在
        validateDocumentExists(updateReqVO.getId());
        // 更新
        DocumentDO updateObj = BeanUtils.toBean(updateReqVO, DocumentDO.class);
        documentMapper.updateById(updateObj);
        // 更新标签绑定（先删后增）
        if (updateReqVO.getTagIds() != null || updateReqVO.getTagNames() != null) {
            try {
                List<DocumentTagDO> oldTags = tagService.getTagsByDocumentId(updateReqVO.getId());
                if (oldTags != null) {
                    for (DocumentTagDO oldTag : oldTags) {
                        tagService.unbindTagFromDocument(updateReqVO.getId(), oldTag.getId());
                    }
                }
                if (updateReqVO.getTagNames() != null && !updateReqVO.getTagNames().isEmpty()) {
                    for (String tagName : updateReqVO.getTagNames()) {
                        Long tagId = tagService.getOrCreateByName(tagName);
                        if (tagId != null) {
                            tagService.bindTagToDocument(updateReqVO.getId(), tagId);
                        }
                    }
                }
                if (updateReqVO.getTagIds() != null) {
                    for (Long tagId : updateReqVO.getTagIds()) {
                        tagService.bindTagToDocument(updateReqVO.getId(), tagId);
                    }
                }
            } catch (Exception e) {
                log.warn("文档更新时绑定标签失败: {}", e.getMessage());
            }
        }
        // 发布文档更新事件
        eventPublisher.publishEvent(new DocumentChangeEvent(this, DocumentChangeEvent.ACTION_UPDATE, updateReqVO.getId()));
    }

    @Override
    public void deleteDocument(Long id) {
        // 校验存在
        validateDocumentExists(id);
        // 删除
        documentMapper.deleteById(id);
        // 发布文档删除事件
        eventPublisher.publishEvent(new DocumentChangeEvent(this, DocumentChangeEvent.ACTION_DELETE, id));
    }

    @Override
    public DocumentDO getDocument(Long id) {
        return documentMapper.selectById(id);
    }

    @Override
    public PageResult<DocumentDO> getDocumentPage(DocumentPageReqVO pageReqVO) {
        // 使用正确的分页查询
        return documentMapper.selectPage(pageReqVO);
    }

    @Override
    public void incrementViewCount(Long id) {
        documentMapper.incrementViewCount(id);
    }

    @Override
    public void incrementDownloadCount(Long id) {
        documentMapper.incrementDownloadCount(id);
    }

    @Override
    public String uploadDocumentFile(byte[] fileContent, String fileName, String fileType) throws Exception {
        // 使用文件服务上传文件到指定目录
        return fileService.createFile(fileContent, fileName, "document", fileType);
    }

    @Override
    public void deleteDocumentFile(String filePath) throws Exception {
        // 提取文件路径中的相对路径部分
        String relativePath = extractRelativePath(filePath);
        if (relativePath != null) {
            // 暂时记录日志，不实际删除文件
            // 实际生产环境中，需要从数据库文件表中找到对应的fileId，然后调用fileService.deleteFile(fileId)
            System.out.println("删除文件: " + relativePath);
        }
    }

    private void validateDocumentExists(Long id) {
        if (documentMapper.selectById(id) == null) {
            throw exception(ErrorCodeConstants.DOCUMENT_NOT_EXISTS);
        }
    }

    /**
     * 从完整URL中提取相对路径
     *
     * @param url 完整URL
     * @return 相对路径
     */
    private String extractRelativePath(String url) {
        if (url == null || url.isEmpty()) {
            return null;
        }
        // 查找最后一个斜杠后的路径
        int lastSlashIndex = url.lastIndexOf('/');
        if (lastSlashIndex > 0) {
            return url.substring(lastSlashIndex + 1);
        }
        return url;
    }

    @Override
    public byte[] getDocumentFileContent(Long id) throws Exception {
        // 1. 获取文档
        DocumentDO document = documentMapper.selectById(id);
        if (document == null) {
            throw exception(ErrorCodeConstants.DOCUMENT_NOT_EXISTS);
        }
        if (StrUtil.isEmpty(document.getFilePath())) {
            throw new IllegalArgumentException("该文档没有关联的文件");
        }

        // 2. 从 filePath URL 中提取 configId 和 path
        // filePath 格式: http://localhost:48080/admin-api/infra/file/37/get/document/20260430/xxx.txt
        String filePath = document.getFilePath();
        String infraPrefix = "/infra/file/";
        int infraIdx = filePath.indexOf(infraPrefix);
        if (infraIdx < 0) {
            throw new IllegalArgumentException("文件路径格式不正确");
        }
        String remainder = filePath.substring(infraIdx + infraPrefix.length());
        // remainder = "37/get/document/20260430/xxx.txt"
        int slashIdx = remainder.indexOf('/');
        if (slashIdx < 0) {
            throw new IllegalArgumentException("文件路径格式不正确");
        }
        Long configId = Long.parseLong(remainder.substring(0, slashIdx));
        // 提取 path（/get/ 之后的部分）
        int getIdx = remainder.indexOf("/get/");
        if (getIdx < 0) {
            throw new IllegalArgumentException("文件路径格式不正确");
        }
        String path = remainder.substring(getIdx + 5);

        // 3. 通过 FileService 获取文件内容
        byte[] content = fileService.getFileContent(configId, path);
        if (content == null) {
            throw new IllegalArgumentException("文件不存在");
        }
        return content;
    }

    /**
     * 根据 filePath URL 读取文件字节流（不依赖文档 ID）
     */
    private byte[] getDocumentFileContentByPath(String filePath) throws Exception {
        if (StrUtil.isEmpty(filePath)) {
            return null;
        }
        String infraPrefix = "/infra/file/";
        int infraIdx = filePath.indexOf(infraPrefix);
        if (infraIdx < 0) {
            return null;
        }
        String remainder = filePath.substring(infraIdx + infraPrefix.length());
        int slashIdx = remainder.indexOf('/');
        if (slashIdx < 0) {
            return null;
        }
        Long configId = Long.parseLong(remainder.substring(0, slashIdx));
        int getIdx = remainder.indexOf("/get/");
        if (getIdx < 0) {
            return null;
        }
        String path = remainder.substring(getIdx + 5);
        return fileService.getFileContent(configId, path);
    }

    private static final int MAX_TEXT_LENGTH = 50000;

    /**
     * 从文件字节流提取纯文本
     */
    public String extractTextFromFile(byte[] fileContent, String fileType) throws IOException {
        if (fileContent == null || fileContent.length == 0) {
            return "";
        }
        String text;
        if (fileType == null) {
            text = new String(fileContent, StandardCharsets.UTF_8);
        } else {
            switch (fileType.toLowerCase()) {
                case "pdf":
                    try (PDDocument doc = PDDocument.load(new ByteArrayInputStream(fileContent))) {
                        text = new PDFTextStripper().getText(doc);
                    }
                    break;
                case "doc":
                    try (WordExtractor ext = new WordExtractor(new ByteArrayInputStream(fileContent))) {
                        text = ext.getText();
                    }
                    break;
                case "docx":
                    try (XWPFDocument doc = new XWPFDocument(new ByteArrayInputStream(fileContent))) {
                        StringBuilder sb = new StringBuilder();
                        for (XWPFParagraph para : doc.getParagraphs()) {
                            if (para.getText() != null) {
                                sb.append(para.getText()).append("\n");
                            }
                        }
                        text = sb.toString();
                    }
                    break;
                case "xls":
                case "xlsx":
                    try (org.apache.poi.ss.usermodel.Workbook wb = org.apache.poi.ss.usermodel.WorkbookFactory.create(new ByteArrayInputStream(fileContent))) {
                        StringBuilder sb = new StringBuilder();
                        for (int i = 0; i < wb.getNumberOfSheets(); i++) {
                            org.apache.poi.ss.usermodel.Sheet sheet = wb.getSheetAt(i);
                            for (org.apache.poi.ss.usermodel.Row row : sheet) {
                                for (org.apache.poi.ss.usermodel.Cell cell : row) {
                                    String v = "";
                                    switch (cell.getCellType()) {
                                        case STRING: v = cell.getStringCellValue(); break;
                                        case NUMERIC: v = String.valueOf(cell.getNumericCellValue()); break;
                                        case BOOLEAN: v = String.valueOf(cell.getBooleanCellValue()); break;
                                        default: break;
                                    }
                                    if (!v.isEmpty()) sb.append(v).append(" ");
                                }
                                sb.append("\n");
                            }
                        }
                        text = sb.toString();
                    }
                    break;
                case "jpg": case "jpeg": case "png": case "gif": case "bmp":
                case "webp": case "svg": case "mp3": case "wav": case "ogg":
                case "mp4": case "webm": case "avi": case "mov": case "zip":
                case "rar": case "7z": case "ppt": case "pptx":
                    return "";
                default:
                    text = new String(fileContent, StandardCharsets.UTF_8);
                    break;
            }
        }
        if (text.length() > MAX_TEXT_LENGTH) {
            text = text.substring(0, MAX_TEXT_LENGTH);
        }
        return text.trim();
    }

}

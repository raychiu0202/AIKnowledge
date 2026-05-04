package cn.iocoder.aios.module.document.controller.admin;

import cn.iocoder.aios.framework.common.pojo.CommonResult;
import cn.iocoder.aios.framework.common.pojo.PageResult;
import cn.iocoder.aios.framework.common.util.object.BeanUtils;
import cn.iocoder.aios.framework.common.util.http.HttpUtils;
import cn.iocoder.aios.module.document.controller.admin.vo.document.DocumentCreateReqVO;
import cn.iocoder.aios.module.document.controller.admin.vo.document.DocumentPageReqVO;
import cn.iocoder.aios.module.document.controller.admin.vo.document.DocumentRespVO;
import cn.iocoder.aios.module.document.controller.admin.vo.document.DocumentUpdateReqVO;
import cn.iocoder.aios.module.document.dal.dataobject.DocumentCategoryDO;
import cn.iocoder.aios.module.document.dal.dataobject.DocumentDO;
import cn.iocoder.aios.module.document.dal.dataobject.DocumentTagDO;
import cn.iocoder.aios.module.document.dal.dataobject.classify.ClassifyLevelDO;
import cn.iocoder.aios.module.document.dal.dataobject.classify.DataCategoryDO;
import cn.iocoder.aios.module.document.service.DocumentCategoryService;
import cn.iocoder.aios.module.document.service.DocumentService;
import cn.iocoder.aios.module.document.service.DocumentTagService;
import cn.iocoder.aios.module.document.service.classify.ClassifyLevelService;
import cn.iocoder.aios.module.document.service.classify.ClassifyRuleService;
import cn.iocoder.aios.module.document.service.classify.DataCategoryService;
import cn.iocoder.aios.module.document.security.SecretLevelInterceptor;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.aios.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 文档")
@RestController
@RequestMapping("/document/document")
@Validated
public class DocumentController {

    @Resource
    private DocumentService documentService;

    @Resource
    private DocumentCategoryService categoryService;

    @Resource
    private DocumentTagService tagService;

    @Resource
    private ClassifyLevelService classifyLevelService;

    @Resource
    private DataCategoryService dataCategoryService;

    @Resource
    private ClassifyRuleService classifyRuleService;

    @Resource
    private SecretLevelInterceptor secretLevelInterceptor;

    @Resource
    private cn.iocoder.aios.module.document.service.AiTagSuggestService aiTagSuggestService;

    @PostMapping("/create")
    @Operation(summary = "创建文档")
    @PreAuthorize("@ss.hasPermission('document:document:create')")
    public CommonResult<Long> createDocument(@Valid @RequestBody DocumentCreateReqVO createReqVO) {
        // 自动规则匹配：如果用户未手动指定密级，使用规则引擎建议
        if (createReqVO.getSecretLevel() == null || createReqVO.getSecretLevel() <= 1) {
            Integer suggestedLevel = classifyRuleService.matchRules(
                    createReqVO.getTitle(),
                    createReqVO.getFileType(),
                    createReqVO.getCategoryId(),
                    createReqVO.getDataCategoryId()
            );
            createReqVO.setSecretLevel(suggestedLevel);
        }
        Long documentId = documentService.createDocument(createReqVO);
        // 处理新标签（用户自由输入的标签名称，自动创建）
        if (createReqVO.getTagNames() != null && !createReqVO.getTagNames().isEmpty()) {
            for (String tagName : createReqVO.getTagNames()) {
                Long tagId = tagService.getOrCreateByName(tagName);
                if (tagId != null) {
                    tagService.bindTagToDocument(documentId, tagId);
                }
            }
        }
        // 绑定已有标签
        if (createReqVO.getTagIds() != null) {
            for (Long tagId : createReqVO.getTagIds()) {
                tagService.bindTagToDocument(documentId, tagId);
            }
        }
        return success(documentId);
    }

    @PutMapping("/update")
    @Operation(summary = "更新文档")
    @PreAuthorize("@ss.hasPermission('document:document:update')")
    public CommonResult<Boolean> updateDocument(@Valid @RequestBody DocumentUpdateReqVO updateReqVO) {
        documentService.updateDocument(updateReqVO);
        // 更新标签绑定（先删后增）
        if (updateReqVO.getTagIds() != null || updateReqVO.getTagNames() != null) {
            // 先移除所有旧的绑定
            List<DocumentTagDO> oldTags = tagService.getTagsByDocumentId(updateReqVO.getId());
            if (oldTags != null) {
                for (DocumentTagDO oldTag : oldTags) {
                    tagService.unbindTagFromDocument(updateReqVO.getId(), oldTag.getId());
                }
            }
            // 处理新标签（用户自由输入的标签名称，自动创建）
            if (updateReqVO.getTagNames() != null && !updateReqVO.getTagNames().isEmpty()) {
                for (String tagName : updateReqVO.getTagNames()) {
                    Long tagId = tagService.getOrCreateByName(tagName);
                    if (tagId != null) {
                        tagService.bindTagToDocument(updateReqVO.getId(), tagId);
                    }
                }
            }
            // 绑定已有标签
            if (updateReqVO.getTagIds() != null) {
                for (Long tagId : updateReqVO.getTagIds()) {
                    tagService.bindTagToDocument(updateReqVO.getId(), tagId);
                }
            }
        }
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除文档")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('document:document:delete')")
    public CommonResult<Boolean> deleteDocument(@RequestParam("id") Long id) {
        documentService.deleteDocument(id);
        return success(true);
    }

    @DeleteMapping("/batch-delete")
    @Operation(summary = "批量删除文档")
    @PreAuthorize("@ss.hasPermission('document:document:delete')")
    public CommonResult<Boolean> batchDeleteDocument(@RequestBody Map<String, List<Long>> body) {
        List<Long> ids = body.get("ids");
        if (ids != null && !ids.isEmpty()) {
            for (Long id : ids) {
                documentService.deleteDocument(id);
            }
        }
        return success(true);
    }

    @PutMapping("/batch-update-secret-level")
    @Operation(summary = "批量修改文档密级")
    @PreAuthorize("@ss.hasPermission('document:document:update')")
    public CommonResult<Boolean> batchUpdateSecretLevel(@RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<Long> ids = (List<Long>) body.get("ids");
        Integer secretLevel = (Integer) body.get("secretLevel");
        if (ids != null && !ids.isEmpty() && secretLevel != null) {
            for (Long id : ids) {
                DocumentDO doc = documentService.getDocument(id);
                if (doc != null) {
                    DocumentUpdateReqVO updateVO = new DocumentUpdateReqVO();
                    updateVO.setId(id);
                    updateVO.setSecretLevel(secretLevel);
                    documentService.updateDocument(updateVO);
                }
            }
        }
        return success(true);
    }

    @PutMapping("/batch-update-category")
    @Operation(summary = "批量修改文档分类")
    @PreAuthorize("@ss.hasPermission('document:document:update')")
    public CommonResult<Boolean> batchUpdateCategory(@RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<Long> ids = (List<Long>) body.get("ids");
        Number categoryId = (Number) body.get("categoryId");
        if (ids != null && !ids.isEmpty() && categoryId != null) {
            for (Long id : ids) {
                DocumentDO doc = documentService.getDocument(id);
                if (doc != null) {
                    DocumentUpdateReqVO updateVO = new DocumentUpdateReqVO();
                    updateVO.setId(id);
                    updateVO.setCategoryId(categoryId.longValue());
                    documentService.updateDocument(updateVO);
                }
            }
        }
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得文档")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('document:document:query')")
    public CommonResult<DocumentRespVO> getDocument(@RequestParam("id") Long id) {
        DocumentDO document = documentService.getDocument(id);
        // 密级权限校验
        if (document != null && !secretLevelInterceptor.hasPermission(document.getSecretLevel())) {
            return success(null); // 无权限时返回空
        }
        DocumentRespVO respVO = BeanUtils.toBean(document, DocumentRespVO.class);
        // 填充分类名称
        fillCategoryName(respVO, document);
        // 填充标签
        fillTags(respVO, id);
        // 填充密级名称
        fillSecretLevelName(respVO, document);
        // 填充数据分类名称
        fillDataCategoryName(respVO, document);
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得文档分页")
    @PreAuthorize("@ss.hasPermission('document:document:query')")
    public CommonResult<PageResult<DocumentRespVO>> getDocumentPage(@Valid DocumentPageReqVO pageVO) {
        // 设置当前用户的密级权限上限
        pageVO.setMaxSecretLevel(secretLevelInterceptor.getCurrentUserMaxSecretLevel());
        PageResult<DocumentDO> pageResult = documentService.getDocumentPage(pageVO);
        PageResult<DocumentRespVO> voPageResult = BeanUtils.toBean(pageResult, DocumentRespVO.class);
        // 批量填充分类名称和标签
        if (voPageResult.getList() != null) {
            // 批量获取分类名称
            List<Long> categoryIds = pageResult.getList().stream()
                    .map(DocumentDO::getCategoryId)
                    .filter(id -> id != null)
                    .distinct()
                    .collect(Collectors.toList());
            Map<Long, String> categoryNameMap = categoryIds.stream()
                    .collect(Collectors.toMap(id -> id, id -> {
                        DocumentCategoryDO cat = categoryService.getCategory(id);
                        return cat != null ? cat.getName() : "";
                    }));
            // 批量获取数据分类名称
            List<Long> dataCategoryIds = pageResult.getList().stream()
                    .map(DocumentDO::getDataCategoryId)
                    .filter(id -> id != null)
                    .distinct()
                    .collect(Collectors.toList());
            Map<Long, String> dataCategoryNameMap = dataCategoryIds.stream()
                    .collect(Collectors.toMap(id -> id, id -> {
                        DataCategoryDO cat = dataCategoryService.getCategory(id);
                        return cat != null ? cat.getName() : "";
                    }));
            for (int i = 0; i < voPageResult.getList().size(); i++) {
                DocumentRespVO vo = voPageResult.getList().get(i);
                DocumentDO doc = pageResult.getList().get(i);
                // 填充分类名称
                if (doc.getCategoryId() != null) {
                    vo.setCategoryName(categoryNameMap.getOrDefault(doc.getCategoryId(), ""));
                }
                // 填充数据分类名称
                if (doc.getDataCategoryId() != null) {
                    vo.setDataCategoryName(dataCategoryNameMap.getOrDefault(doc.getDataCategoryId(), ""));
                }
                // 填充标签
                fillTags(vo, doc.getId());
                // 填充密级名称
                fillSecretLevelName(vo, doc);
            }
        }
        return success(voPageResult);
    }

    @PostMapping("/view")
    @Operation(summary = "浏览文档")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('document:document:query')")
    public CommonResult<Boolean> viewDocument(@RequestParam("id") Long id) {
        documentService.incrementViewCount(id);
        return success(true);
    }

    @PostMapping("/download")
    @Operation(summary = "下载文档")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('document:document:query')")
    public CommonResult<Boolean> downloadDocument(@RequestParam("id") Long id) {
        documentService.incrementDownloadCount(id);
        return success(true);
    }

    @GetMapping("/download-file")
    @Operation(summary = "下载文档文件")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('document:document:query')")
    public void downloadFile(@RequestParam("id") Long id, HttpServletResponse response) throws Exception {
        // 1. 获取文档信息
        DocumentDO document = documentService.getDocument(id);
        if (document == null) {
            throw new IllegalArgumentException("文档不存在");
        }
        // 1.1 密级权限校验
        if (!secretLevelInterceptor.hasPermission(document.getSecretLevel())) {
            response.setStatus(403);
            response.getWriter().write("您没有下载该文档的权限");
            return;
        }
        // 2. 增加下载次数
        documentService.incrementDownloadCount(id);
        // 3. 获取文件内容
        byte[] content = documentService.getDocumentFileContent(id);
        // 4. 设置响应头并写入文件
        String fileName = document.getFileName() != null ? document.getFileName() : "download";
        String contentType = resolveContentType(document.getFileType());
        response.setContentType(contentType);
        response.setHeader("Content-Disposition", "attachment;filename=" + HttpUtils.encodeUtf8(fileName));
        response.setContentLength(content.length);
        response.getOutputStream().write(content);
        response.getOutputStream().flush();
    }

    @GetMapping("/preview-file")
    @Operation(summary = "预览文档文件（浏览器内打开）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('document:document:query')")
    public void previewFile(@RequestParam("id") Long id, HttpServletResponse response) throws Exception {
        // 1. 获取文档信息
        DocumentDO document = documentService.getDocument(id);
        if (document == null) {
            throw new IllegalArgumentException("文档不存在");
        }
        // 1.1 密级权限校验
        if (!secretLevelInterceptor.hasPermission(document.getSecretLevel())) {
            response.setStatus(403);
            response.getWriter().write("您没有查看该文档的权限");
            return;
        }
        // 2. 增加浏览次数
        documentService.incrementViewCount(id);
        // 3. 获取文件内容
        byte[] content = documentService.getDocumentFileContent(id);
        // 4. 设置响应头（inline = 浏览器内打开）
        String fileName = document.getFileName() != null ? document.getFileName() : "preview";
        String contentType = resolveContentType(document.getFileType());
        response.setContentType(contentType);
        response.setHeader("Content-Disposition", "inline;filename=" + HttpUtils.encodeUtf8(fileName));
        response.setContentLength(content.length);
        response.getOutputStream().write(content);
        response.getOutputStream().flush();
    }

    // ========== Content-Type 映射 ==========

    private String resolveContentType(String fileType) {
        if (fileType == null) {
            return "application/octet-stream";
        }
        switch (fileType.toLowerCase()) {
            // 文档
            case "pdf":
                return "application/pdf";
            case "doc":
                return "application/msword";
            case "docx":
                return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            case "xls":
                return "application/vnd.ms-excel";
            case "xlsx":
                return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            case "ppt":
                return "application/vnd.ms-powerpoint";
            case "pptx":
                return "application/vnd.openxmlformats-officedocument.presentationml.presentation";
            // 文本
            case "txt":
            case "md":
            case "csv":
            case "log":
                return "text/plain; charset=UTF-8";
            case "json":
                return "application/json; charset=UTF-8";
            case "xml":
                return "text/xml; charset=UTF-8";
            case "html":
            case "htm":
                return "text/html; charset=UTF-8";
            // 图片
            case "jpg":
            case "jpeg":
                return "image/jpeg";
            case "png":
                return "image/png";
            case "gif":
                return "image/gif";
            case "bmp":
                return "image/bmp";
            case "webp":
                return "image/webp";
            case "svg":
                return "image/svg+xml";
            // 音频
            case "mp3":
                return "audio/mpeg";
            case "wav":
                return "audio/wav";
            case "ogg":
                return "audio/ogg";
            // 视频
            case "mp4":
                return "video/mp4";
            case "webm":
                return "video/webm";
            // 压缩
            case "zip":
                return "application/zip";
            case "rar":
                return "application/x-rar-compressed";
            case "7z":
                return "application/x-7z-compressed";
            default:
                return "application/octet-stream";
        }
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "上传文档文件")
    @PreAuthorize("@ss.hasPermission('document:document:upload')")
    public CommonResult<String> uploadDocumentFile(@Parameter(description = "文件", required = true)
                                                       @RequestPart("file") MultipartFile file) throws Exception {
        String fileType = file.getContentType();
        String fileName = file.getOriginalFilename();
        String filePath = documentService.uploadDocumentFile(file.getBytes(), fileName, fileType);
        return success(filePath);
    }

    @PostMapping("/suggest-tags")
    @Operation(summary = "AI 智能标签推荐")
    public CommonResult<java.util.List<String>> suggestTags(@RequestBody Map<String, String> body) {
        String title = body.get("title");
        String summary = body.get("summary");
        String content = body.get("content");
        java.util.List<String> tags = aiTagSuggestService.suggestTags(title, summary, content);
        return success(tags);
    }

    @PostMapping(value = "/suggest-tags-from-file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "AI 基于文档内容的智能标签推荐")
    public CommonResult<java.util.List<String>> suggestTagsFromFile(
            @Parameter(description = "文件", required = true) @RequestPart("file") MultipartFile file,
            @Parameter(description = "文档标题") @RequestParam(value = "title", required = false) String title) throws Exception {
        String fileName = file.getOriginalFilename();
        String fileType = fileName != null && fileName.contains(".")
                ? fileName.substring(fileName.lastIndexOf(".") + 1) : "";
        String extractedText = documentService
                .extractTextFromFile(file.getBytes(), fileType);
        java.util.List<String> tags = aiTagSuggestService.suggestTags(
                title != null ? title : (fileName != null ? fileName.split("\\.")[0] : ""),
                null,
                extractedText);
        return success(tags);
    }

    // ========== 私有方法：填充关联数据 ==========

    private void fillCategoryName(DocumentRespVO respVO, DocumentDO document) {
        if (document != null && document.getCategoryId() != null) {
            DocumentCategoryDO category = categoryService.getCategory(document.getCategoryId());
            if (category != null) {
                respVO.setCategoryName(category.getName());
            }
        }
    }

    private void fillTags(DocumentRespVO respVO, Long documentId) {
        List<DocumentTagDO> tags = tagService.getTagsByDocumentId(documentId);
        if (tags != null && !tags.isEmpty()) {
            respVO.setTags(tags.stream().map(tag -> {
                DocumentRespVO.TagSimpleVO simpleVO = new DocumentRespVO.TagSimpleVO();
                simpleVO.setId(tag.getId());
                simpleVO.setName(tag.getName());
                simpleVO.setColor(tag.getColor());
                return simpleVO;
            }).collect(Collectors.toList()));
        }
    }

    private void fillSecretLevelName(DocumentRespVO respVO, DocumentDO document) {
        if (document != null && document.getSecretLevel() != null) {
            ClassifyLevelDO level = classifyLevelService.getLevelByLevel(document.getSecretLevel());
            if (level != null) {
                respVO.setSecretLevelName(level.getName());
            }
        }
    }

    private void fillDataCategoryName(DocumentRespVO respVO, DocumentDO document) {
        if (document != null && document.getDataCategoryId() != null) {
            DataCategoryDO dataCategory = dataCategoryService.getCategory(document.getDataCategoryId());
            if (dataCategory != null) {
                respVO.setDataCategoryName(dataCategory.getName());
            }
        }
    }

}

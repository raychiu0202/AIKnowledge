package cn.iocoder.aios.module.document.service.classify;

import cn.iocoder.aios.module.document.controller.admin.classify.vo.ClassifyApplyReqVO;
import cn.iocoder.aios.module.document.controller.admin.classify.vo.ClassifyBatchReqVO;

public interface ClassifyApplyService {

    /**
     * 手动标注文档密级
     */
    void markDocument(ClassifyApplyReqVO reqVO);

    /**
     * 批量标注文档密级
     */
    void batchMarkDocuments(ClassifyBatchReqVO reqVO);

    /**
     * AI建议密级（基于规则匹配）
     */
    Integer suggestLevel(Long documentId);

}

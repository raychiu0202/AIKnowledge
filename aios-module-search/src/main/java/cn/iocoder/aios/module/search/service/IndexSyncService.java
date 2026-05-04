package cn.iocoder.aios.module.search.service;

/**
 * 索引同步 Service 接口
 *
 * @author AI Knowledge Team
 */
public interface IndexSyncService {

    /**
     * 同步单个文档到 ES
     *
     * @param docId 文档ID
     */
    void syncDocument(Long docId);

    /**
     * 从 ES 删除文档索引
     *
     * @param docId 文档ID
     */
    void removeDocument(Long docId);

    /**
     * 全量同步所有文档到 ES
     *
     * @return 同步的文档数量
     */
    long syncAll();

}

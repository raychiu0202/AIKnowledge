package cn.iocoder.aios.module.document.event;

import org.springframework.context.ApplicationEvent;

/**
 * 文档变更事件
 *
 * @author AI Knowledge Team
 */
public class DocumentChangeEvent extends ApplicationEvent {

    /**
     * 变更动作
     */
    private final String action;

    /**
     * 文档ID
     */
    private final Long docId;

    public DocumentChangeEvent(Object source, String action, Long docId) {
        super(source);
        this.action = action;
        this.docId = docId;
    }

    public String getAction() {
        return action;
    }

    public Long getDocId() {
        return docId;
    }

    /** 创建 */
    public static final String ACTION_CREATE = "create";
    /** 更新 */
    public static final String ACTION_UPDATE = "update";
    /** 删除 */
    public static final String ACTION_DELETE = "delete";

}

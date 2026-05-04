package cn.iocoder.aios.module.document.enums;

import cn.iocoder.aios.framework.common.exception.ErrorCode;

/**
 * Document 错误码枚举类
 *
 * document 文档管理，使用 2-000-000-000 段
 */
public interface ErrorCodeConstants {

    // ========== 文档分类模块 2-000-001-000 ==========
    ErrorCode CATEGORY_NOT_EXISTS = new ErrorCode(2_000_001_000, "文档分类不存在");
    ErrorCode CATEGORY_NAME_DUPLICATE = new ErrorCode(2_000_001_001, "已经存在该名称的分类");
    ErrorCode CATEGORY_HAS_CHILDREN = new ErrorCode(2_000_001_002, "分类下存在子分类，无法删除");
    ErrorCode CATEGORY_HAS_DOCUMENTS = new ErrorCode(2_000_001_003, "分类下存在文档，无法删除");

    // ========== 文档标签模块 2-000-002-000 ==========
    ErrorCode TAG_NOT_EXISTS = new ErrorCode(2_000_002_000, "文档标签不存在");
    ErrorCode TAG_NAME_DUPLICATE = new ErrorCode(2_000_002_001, "已经存在该名称的标签");

    // ========== 文档模块 2-000-003-000 ==========
    ErrorCode DOCUMENT_NOT_EXISTS = new ErrorCode(2_000_003_000, "文档不存在");
    ErrorCode DOCUMENT_TITLE_DUPLICATE = new ErrorCode(2_000_003_001, "已经存在该标题的文档");

    // ========== 文档版本模块 2-000-004-000 ==========
    ErrorCode VERSION_NOT_EXISTS = new ErrorCode(2_000_004_000, "文档版本不存在");
    ErrorCode VERSION_DUPLICATE = new ErrorCode(2_000_004_001, "该版本号已存在");

}

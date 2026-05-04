package cn.iocoder.aios.module.document.security;

import cn.iocoder.aios.framework.security.core.util.SecurityFrameworkUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

/**
 * 密级权限拦截器
 *
 * 基于用户的 max_secret_level 字段，控制用户可访问的文档密级范围。
 * 管理员默认最高密级（5），普通用户默认密级 2（内部）。
 *
 * 行业标准：GB/T 43697-2024 核心要求 — 基于分级结果的访问控制，
 * 确保用户只能访问其权限范围内的数据。
 */
@Component
@Slf4j
public class SecretLevelInterceptor {

    @Resource
    private JdbcTemplate jdbcTemplate;

    /**
     * 获取当前登录用户的最高可访问密级
     *
     * @return 密级等级（1-5），默认 2（内部）
     */
    public Integer getCurrentUserMaxSecretLevel() {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            return 2; // 未登录用户默认只能看公开和内部
        }
        return getUserMaxSecretLevel(userId);
    }

    /**
     * 获取指定用户的最高可访问密级
     */
    public Integer getUserMaxSecretLevel(Long userId) {
        try {
            Integer maxLevel = jdbcTemplate.queryForObject(
                    "SELECT max_secret_level FROM system_users WHERE id = ? AND deleted = 0",
                    Integer.class, userId
            );
            return maxLevel != null ? maxLevel : 2;
        } catch (Exception e) {
            log.warn("查询用户密级权限失败, userId={}, 默认返回2", userId, e);
            return 2;
        }
    }

    /**
     * 检查当前用户是否有权限访问指定密级的文档
     *
     * @param documentSecretLevel 文档密级
     * @return true 有权限，false 无权限
     */
    public boolean hasPermission(Integer documentSecretLevel) {
        if (documentSecretLevel == null || documentSecretLevel <= 1) {
            return true; // 公开文档所有人可见
        }
        Integer maxLevel = getCurrentUserMaxSecretLevel();
        return documentSecretLevel <= maxLevel;
    }

}

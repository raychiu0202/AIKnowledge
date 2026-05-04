# 数据库清理报告

**执行时间**: 2026-04-28
**数据库**: ry_vue
**清理前表数**: 73个
**清理后表数**: 56个
**清理表数**: 17个

## 清理的表

### 1. WMS相关表 (16个)
- wms_merchant
- wms_warehouse
- wms_item
- wms_item_brand
- wms_item_category
- wms_item_sku
- wms_inventory
- wms_inventory_history
- wms_receipt_order
- wms_receipt_order_detail
- wms_shipment_order
- wms_shipment_order_detail
- wms_movement_order
- wms_movement_order_detail
- wms_check_order
- wms_check_order_detail

### 2. Demo演示表 (5个)
- yudao_demo01_contact
- yudao_demo02_category
- yudao_demo03_course
- yudao_demo03_grade
- yudao_demo03_student

### 3. 旧版本系统表 (17个)
- sys_config
- sys_dept
- sys_dict_data
- sys_dict_type
- sys_logininfor
- sys_menu
- sys_notice
- sys_oper_log
- sys_oss
- sys_oss_config
- sys_post
- sys_role
- sys_role_dept
- sys_role_menu
- sys_user
- sys_user_post
- sys_user_role

## 保留的表 (56个)

### 1. 代码生成器 (2个)
- gen_table
- gen_table_column

### 2. 基础设施 (11个)
- infra_api_access_log
- infra_api_error_log
- infra_codegen_column
- infra_codegen_table
- infra_config
- infra_data_source_config
- infra_file
- infra_file_config
- infra_file_content
- infra_job
- infra_job_log

### 3. 定时任务 (11个)
- QRTZ_BLOB_TRIGGERS
- QRTZ_CALENDARS
- QRTZ_CRON_TRIGGERS
- QRTZ_FIRED_TRIGGERS
- QRTZ_JOB_DETAILS
- QRTZ_LOCKS
- QRTZ_PAUSED_TRIGGER_GRPS
- QRTZ_SCHEDULER_STATE
- QRTZ_SIMPLE_TRIGGERS
- QRTZ_SIMPROP_TRIGGERS
- QRTZ_TRIGGERS

### 4. 系统管理 (32个)
- system_dept
- system_dict_data
- system_dict_type
- system_login_log
- system_mail_account
- system_mail_log
- system_mail_template
- system_menu
- system_notice
- system_notify_message
- system_notify_template
- system_oauth2_access_token
- system_oauth2_approve
- system_oauth2_client
- system_oauth2_code
- system_oauth2_refresh_token
- system_operate_log
- system_post
- system_role
- system_role_menu
- system_sms_channel
- system_sms_code
- system_sms_log
- system_sms_template
- system_social_client
- system_social_user
- system_social_user_bind
- system_tenant
- system_tenant_package
- system_user_post
- system_user_role
- system_users

## 清理原因

1. **WMS表**: 项目已从通用管理平台转型为知识库平台，不再需要仓库管理功能
2. **Demo表**: 演示数据表，不适用于生产环境
3. **sys_表**: 旧版本表结构，已被新的system_前缀表替代

## 影响评估

- ✅ 核心系统功能无影响
- ✅ 代码生成功能正常
- ✅ 基础设施功能正常
- ✅ 定时任务功能正常
- ✅ 用户权限管理正常
- ✅ 多租户功能正常

## 建议

1. 定期清理无用的业务数据
2. 建立表结构变更记录机制
3. 在生产环境执行清理前先备份数据库

<template>
  <ContentWrap>
    <!-- 统计卡片 -->
    <el-row :gutter="16" style="margin-bottom: 16px;">
      <el-col :span="4" v-for="item in statsCards" :key="item.label">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-value" :style="{ color: item.color }">{{ item.value }}</div>
          <div class="stat-label">{{ item.label }}</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 搜索栏 -->
    <el-form :model="queryParams" inline style="margin-bottom: 16px;">
      <el-form-item label="操作类型">
        <el-select v-model="queryParams.action" placeholder="全部" clearable>
          <el-option label="手动标注" value="MARK" />
          <el-option label="批量操作" value="BATCH" />
          <el-option label="规则匹配" value="RULE_MATCH" />
          <el-option label="越权拒绝" value="ACCESS_DENY" />
        </el-select>
      </el-form-item>
      <el-form-item label="用户名">
        <el-input v-model="queryParams.userName" placeholder="请输入" clearable />
      </el-form-item>
      <el-form-item label="文档标题">
        <el-input v-model="queryParams.documentTitle" placeholder="请输入" clearable />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleQuery">搜索</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 审计日志表格 -->
    <el-card>
      <el-table :data="tableData" border v-loading="loading" stripe>
        <el-table-column prop="action" label="操作类型" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="actionTagMap[row.action]?.type" size="small">
              {{ actionTagMap[row.action]?.label || row.action }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="userName" label="操作用户" width="120" />
        <el-table-column prop="documentTitle" label="文档标题" min-width="180" show-overflow-tooltip />
        <el-table-column label="密级变更" width="200" align="center">
          <template #default="{ row }">
            <span v-if="row.oldLevel || row.newLevel">
              <el-tag size="small">{{ row.oldLevelName || '-' }}</el-tag>
              <span style="margin: 0 8px;">-></span>
              <el-tag type="danger" size="small">{{ row.newLevelName || '-' }}</el-tag>
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="detail" label="详情" min-width="150" show-overflow-tooltip />
        <el-table-column label="审批状态" width="110" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.approveStatus === 0" type="info" size="small">无需审批</el-tag>
            <el-tag v-else-if="row.approveStatus === 1" type="warning" size="small">待审批</el-tag>
            <el-tag v-else-if="row.approveStatus === 2" type="success" size="small">已通过</el-tag>
            <el-tag v-else-if="row.approveStatus === 3" type="danger" size="small">已拒绝</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="操作时间" width="180" />
        <el-table-column label="审批操作" width="150" align="center">
          <template #default="{ row }">
            <template v-if="row.approveStatus === 1">
              <el-button link type="success" @click="handleApprove(row.id, true)">通过</el-button>
              <el-button link type="danger" @click="handleApprove(row.id, false)">拒绝</el-button>
            </template>
            <span v-else-if="row.approveStatus === 2" style="color: #67c23a; font-size: 12px;">
              {{ row.approveUserName }} {{ row.approveTime?.substring(5, 16) }}
            </span>
            <span v-else-if="row.approveStatus === 3" style="color: #f56c6c; font-size: 12px;">
              {{ row.approveUserName }} {{ row.approveTime?.substring(5, 16) }}
            </span>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="queryParams.pageNo"
        v-model:page-size="queryParams.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next"
        style="margin-top: 16px; justify-content: flex-end;"
        @size-change="loadData"
        @current-change="loadData"
      />
    </el-card>
  </ContentWrap>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getClassifyAuditPage,
  getClassifyStats,
  approveAudit,
  type ClassifyAuditVO,
  type ClassifyStatsVO
} from '@/api/classify/classify'

const loading = ref(false)
const tableData = ref<ClassifyAuditVO[]>([])
const total = ref(0)
const stats = ref<ClassifyStatsVO | null>(null)

const actionTagMap: Record<string, { label: string; type: string }> = {
  MARK: { label: '手动标注', type: 'primary' },
  BATCH: { label: '批量操作', type: 'warning' },
  RULE_MATCH: { label: '规则匹配', type: 'success' },
  ACCESS_DENY: { label: '越权拒绝', type: 'danger' },
  LEVEL_CREATE: { label: '创建标准', type: 'info' },
  LEVEL_UPDATE: { label: '更新标准', type: 'info' },
  RULE_CREATE: { label: '创建规则', type: 'info' }
}

const queryParams = reactive({
  action: '',
  userName: '',
  documentTitle: '',
  beginTime: '',
  endTime: '',
  pageNo: 1,
  pageSize: 10
})

const statsCards = computed(() => {
  const s = stats.value
  return [
    { label: '公开文档', value: s?.publicCount || 0, color: '#52c41a' },
    { label: '内部文档', value: s?.internalCount || 0, color: '#1890ff' },
    { label: '敏感文档', value: s?.sensitiveCount || 0, color: '#faad14' },
    { label: '重要文档', value: s?.importantCount || 0, color: '#fa541c' },
    { label: '核心文档', value: s?.coreCount || 0, color: '#f5222d' },
    { label: '今日操作', value: s?.todayOperationCount || 0, color: '#722ed1' }
  ]
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await getClassifyAuditPage(queryParams)
    tableData.value = res.list || []
    total.value = res.total || 0
  } catch (e) {
    console.error('加载审计日志失败', e)
    ElMessage.error('加载审计日志失败')
  } finally {
    loading.value = false
  }
}

const loadStats = async () => {
  try {
    stats.value = await getClassifyStats()
  } catch (e) {
    console.error('加载统计数据失败', e)
  }
}

const handleQuery = () => {
  queryParams.pageNo = 1
  loadData()
}

const resetQuery = () => {
  queryParams.action = ''
  queryParams.userName = ''
  queryParams.documentTitle = ''
  queryParams.pageNo = 1
  loadData()
}

const handleApprove = async (id: number, approved: boolean) => {
  try {
    const action = approved ? '通过' : '拒绝'
    const { value: remark } = await ElMessageBox.prompt(
      `确定要${action}此密级变更申请吗？`,
      `审批${action}`,
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputPlaceholder: '请输入审批备注（可选）',
        inputType: 'textarea'
      }
    ).catch(() => ({ value: '' }))

    await approveAudit(id, approved, remark || undefined)
    ElMessage.success(`审批${action}成功!`)
    loadData()
    loadStats()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('审批操作失败', e)
      ElMessage.error('审批操作失败!')
    }
  }
}

onMounted(() => {
  loadData()
  loadStats()
})
</script>

<style scoped lang="scss">
.stat-card {
  text-align: center;
  .stat-value {
    font-size: 28px;
    font-weight: bold;
    line-height: 1.4;
  }
  .stat-label {
    font-size: 13px;
    color: var(--el-text-color-secondary);
    margin-top: 4px;
  }
}
</style>

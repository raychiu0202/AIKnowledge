<template>
  <div class="knowledge-dashboard">
    <!-- 欢迎区域 + 搜索 -->
    <el-card shadow="never" class="welcome-card">
      <div class="welcome-content">
        <div class="welcome-left">
          <el-avatar :src="avatar" :size="60">
            <img src="@/assets/imgs/avatar.gif" alt="" />
          </el-avatar>
          <div class="welcome-text">
            <div class="greeting">欢迎回来，{{ username }}</div>
            <div class="date-text">{{ todayStr }}</div>
          </div>
        </div>
      </div>
      <!-- 搜索栏 -->
      <div class="search-wrapper">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索文档标题、摘要、正文内容..."
          size="large"
          clearable
          class="search-input"
          @keyup.enter="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
          <template #append>
            <el-button type="primary" @click="handleSearch" :loading="searching">
              搜索
            </el-button>
          </template>
        </el-input>
      </div>
    </el-card>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stats-row">
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background-color: #409EFF;">
            <Icon icon="ep:document" :size="28" color="#fff" />
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalDocs || 0 }}</div>
            <div class="stat-label">文档总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background-color: #67C23A;">
            <Icon icon="ep:check" :size="28" color="#fff" />
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.publishedDocs || 0 }}</div>
            <div class="stat-label">已发布</div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background-color: #E6A23C;">
            <Icon icon="ep:plus" :size="28" color="#fff" />
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.monthlyNewDocs || 0 }}</div>
            <div class="stat-label">本月新增</div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background-color: #F56C6C;">
            <Icon icon="ep:folder" :size="28" color="#fff" />
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ formatSize(stats.totalStorage) }}</div>
            <div class="stat-label">存储用量</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 最近文档 + 快捷入口 -->
    <el-row :gutter="16" class="content-row">
      <el-col :xs="24" :lg="16">
        <el-card shadow="never">
          <template #header>
            <span>最近文档</span>
          </template>
          <el-table :data="recentDocs" stripe style="width: 100%" v-if="recentDocs.length > 0" :show-header="true">
            <el-table-column prop="title" label="标题" min-width="200">
              <template #default="{ row }">
                <el-link type="primary" @click="handleViewDoc(row.id)">{{ row.title }}</el-link>
              </template>
            </el-table-column>
            <el-table-column prop="secretLevelName" label="密级" width="80" align="center">
              <template #default="{ row }">
                <el-tag v-if="row.secretLevelName" size="small" type="info">{{ row.secretLevelName }}</el-tag>
                <span v-else style="color:#999">-</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="80" align="center">
              <template #default="{ row }">
                <el-tag v-if="row.status === 0" type="info" size="small">草稿</el-tag>
                <el-tag v-else-if="row.status === 1" type="success" size="small">已发布</el-tag>
                <el-tag v-else type="warning" size="small">已归档</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="170" />
          </el-table>
          <el-empty v-else description="暂无文档" :image-size="60" />
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="8">
        <el-card shadow="never">
          <template #header>
            <span>快捷入口</span>
          </template>
          <div class="shortcut-grid">
            <div v-for="item in shortcuts" :key="item.name" class="shortcut-item" @click="router.push(item.url)">
              <div class="shortcut-icon" :style="{ backgroundColor: item.color }">
                <Icon :icon="item.icon" :size="22" color="#fff" />
              </div>
              <span class="shortcut-name">{{ item.name }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :xs="24" :lg="12">
        <el-card shadow="never">
          <template #header>
            <span>密级分布</span>
          </template>
          <Echart :options="secretLevelChart" :height="280" />
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="12">
        <el-card shadow="never">
          <template #header>
            <span>文件类型分布</span>
          </template>
          <Echart :options="fileTypeChart" :height="280" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script lang="ts" setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/modules/user'
import {
  getDashboardStats,
  getDashboardRecentDocs,
  getSecretLevelDistribution,
  getFileTypeDistribution,
  type DashboardStatsVO,
  type DashboardRecentDocVO
} from '@/api/document/dashboard'

defineOptions({ name: 'Index' })

const router = useRouter()
const userStore = useUserStore()
const avatar = userStore.getUser.avatar
const username = userStore.getUser.nickname

// 今天日期
const todayStr = new Date().toLocaleDateString('zh-CN', {
  year: 'numeric', month: 'long', day: 'numeric', weekday: 'long'
})

// 搜索
const searchKeyword = ref('')
const searching = ref(false)
const handleSearch = async () => {
  if (!searchKeyword.value.trim()) return
  searching.value = true
  try {
    router.push({ path: '/document/search', query: { keyword: searchKeyword.value.trim() } })
  } finally {
    searching.value = false
  }
}

// 统计
const stats = reactive<DashboardStatsVO>({
  totalDocs: 0, publishedDocs: 0, draftDocs: 0, monthlyNewDocs: 0, totalStorage: 0
})

// 最近文档
const recentDocs = ref<DashboardRecentDocVO[]>([])

// 快捷入口
const shortcuts = [
  { name: '文档列表', icon: 'ep:document', url: '/document/list', color: '#409EFF' },
  { name: '文档搜索', icon: 'ep:search', url: '/document/search', color: '#7C3AED' },
  { name: '分类管理', icon: 'ep:folder', url: '/document/category-manage', color: '#67C23A' },
  { name: '分级管理', icon: 'ep:lock', url: '/document/classify-manage', color: '#E6A23C' },
  { name: '分级审计', icon: 'ep:data-analysis', url: '/document/classify-audit', color: '#F56C6C' },
  { name: '上传文档', icon: 'ep:upload', url: '/document/upload', color: '#909399' }
]

// 图表
const secretLevelChart = reactive<any>({
  tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
  legend: { orient: 'vertical', left: 'left' },
  series: [{
    type: 'pie', radius: ['40%', '70%'], center: ['60%', '50%'],
    label: { formatter: '{b}\n{c}篇' },
    data: []
  }]
})

const fileTypeChart = reactive<any>({
  tooltip: { trigger: 'axis' },
  xAxis: { type: 'category', data: [] },
  yAxis: { type: 'value' },
  series: [{
    type: 'bar', data: [],
    itemStyle: {
      color: '#409EFF',
      borderRadius: [4, 4, 0, 0]
    }
  }]
})

// 查看文档
const handleViewDoc = (id: number) => {
  router.push({ path: '/document/list', query: { highlight: String(id) } })
}

// 格式化大小
const formatSize = (bytes: number) => {
  if (!bytes) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return (bytes / Math.pow(k, i)).toFixed(1) + ' ' + sizes[i]
}

// 加载数据
onMounted(async () => {
  try {
    const [statsData, recentData, secretData, fileData] = await Promise.all([
      getDashboardStats(),
      getDashboardRecentDocs(),
      getSecretLevelDistribution(),
      getFileTypeDistribution()
    ])
    if (statsData) Object.assign(stats, statsData)
    if (recentData) recentDocs.value = recentData as any
    // 密级分布图表
    if (secretData && (secretData as any).length > 0) {
      const colors = ['#909399', '#67C23A', '#409EFF', '#E6A23C', '#F56C6C', '#C45656']
      secretLevelChart.series[0].data = (secretData as any).map((item: any, i: number) => ({
        name: item.name, value: item.count, itemStyle: { color: colors[i % colors.length] }
      }))
    }
    // 文件类型分布图表
    if (fileData && (fileData as any).length > 0) {
      fileTypeChart.xAxis.data = (fileData as any).map((item: any) => item.name.toUpperCase())
      fileTypeChart.series[0].data = (fileData as any).map((item: any) => item.count)
    }
  } catch (e) {
    console.error('加载首页数据失败', e)
  }
})
</script>

<style scoped lang="scss">
.knowledge-dashboard {
  .welcome-card {
    margin-bottom: 16px;

    .welcome-content {
      display: flex;
      align-items: center;
      margin-bottom: 16px;

      .welcome-left {
        display: flex;
        align-items: center;
        gap: 16px;

        .welcome-text {
          .greeting {
            font-size: 20px;
            font-weight: 500;
          }
          .date-text {
            font-size: 14px;
            color: #909399;
            margin-top: 4px;
          }
        }
      }
    }

    .search-wrapper {
      max-width: 700px;
      margin: 0 auto;

      .search-input {
        :deep(.el-input__wrapper) {
          border-radius: 20px 0 0 20px;
          padding: 4px 16px;
        }
        :deep(.el-input-group__append) {
          border-radius: 0 20px 20px 0;
          background-color: var(--el-color-primary);
          color: #fff;
          border: none;
          padding: 0 20px;
        }
      }
    }
  }

  .stats-row {
    margin-bottom: 16px;

    .stat-card {
      display: flex;
      align-items: center;
      padding: 16px;

      :deep(.el-card__body) {
        display: flex;
        align-items: center;
        gap: 16px;
        width: 100%;
        padding: 8px 0;
      }

      .stat-icon {
        width: 52px;
        height: 52px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        flex-shrink: 0;
      }

      .stat-info {
        .stat-value {
          font-size: 24px;
          font-weight: 600;
          color: var(--el-text-color-primary);
        }
        .stat-label {
          font-size: 13px;
          color: #909399;
          margin-top: 2px;
        }
      }
    }
  }

  .content-row {
    margin-bottom: 16px;
  }

  .shortcut-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 12px;

    .shortcut-item {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 8px;
      padding: 12px 8px;
      border-radius: 8px;
      cursor: pointer;
      transition: background-color 0.2s;

      &:hover {
        background-color: #f5f7fa;
      }

      .shortcut-icon {
        width: 40px;
        height: 40px;
        border-radius: 10px;
        display: flex;
        align-items: center;
        justify-content: center;
      }

      .shortcut-name {
        font-size: 13px;
        color: var(--el-text-color-regular);
      }
    }
  }

  .chart-row {
    margin-bottom: 16px;
  }
}
</style>

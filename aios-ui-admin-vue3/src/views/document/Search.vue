<template>
  <ContentWrap>
    <el-card class="search-card">
      <template #header>
        <div class="card-header">
          <span>智能搜索</span>
          <el-button type="primary" link size="small" @click="handleSyncIndex">
            同步索引
          </el-button>
        </div>
      </template>

      <!-- 搜索区域 -->
      <div class="search-area">
        <el-input
          v-model="searchKeyword"
          placeholder="输入问题或关键词搜索..."
          size="large"
          clearable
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

      <!-- 高级筛选 -->
      <div class="filter-area" v-if="showFilter">
        <el-row :gutter="16">
          <el-col :span="6">
            <el-select v-model="filterSecretLevel" placeholder="密级筛选" clearable size="default">
              <el-option label="公开" :value="1" />
              <el-option label="内部" :value="2" />
              <el-option label="敏感" :value="3" />
              <el-option label="重要" :value="4" />
              <el-option label="核心" :value="5" />
            </el-select>
          </el-col>
        </el-row>
      </div>
      <div class="filter-toggle">
        <el-button link size="small" @click="showFilter = !showFilter">
          {{ showFilter ? '收起筛选' : '展开筛选' }}
        </el-button>
      </div>

      <!-- 搜索历史 -->
      <div v-if="searchHistory.length > 0 && !hasSearched" class="search-history">
        <div class="history-title">
          <span>搜索历史</span>
          <el-button link @click="clearHistory" size="small">清空历史</el-button>
        </div>
        <div class="history-tags">
          <el-tag
            v-for="(item, index) in searchHistory"
            :key="index"
            @click="searchHistoryItem(item)"
            closable
            @close="removeHistoryItem(index)"
            style="margin: 4px; cursor: pointer"
          >
            {{ item }}
          </el-tag>
        </div>
      </div>

      <!-- 视图切换 Tab -->
      <div v-if="hasSearched" class="view-tabs">
        <el-radio-group v-model="activeView" size="default">
          <el-radio-button value="list">列表</el-radio-button>
          <el-radio-button value="graph">图谱</el-radio-button>
        </el-radio-group>
      </div>

      <!-- 列表视图 -->
      <template v-if="activeView === 'list'">
        <!-- AI 回答区域 -->
        <div v-if="aiAnswer" class="ai-answer-section">
          <div class="ai-answer-header">
            <el-icon :size="18"><ChatDotRound /></el-icon>
            <span>AI 回答（基于知识库检索）</span>
          </div>
          <div class="ai-answer-content">
            <div class="ai-answer-text" v-html="formatAiAnswer(aiAnswer)"></div>
            <div v-if="aiSources.length > 0" class="ai-sources">
              <el-icon><Document /></el-icon>
              <span>来源：{{ aiSources.join(' / ') }}</span>
            </div>
          </div>
          <div class="ai-answer-actions">
            <el-button type="primary" link @click="goToChat">
              继续追问 → 进入 AI 对话
            </el-button>
          </div>
        </div>

        <!-- 搜索结果 - 文档列表 -->
        <div v-if="searchResults.length > 0" class="search-results">
          <div class="result-count">
            找到 {{ totalResults }} 个相关文档
          </div>
          <el-card
            v-for="item in searchResults"
            :key="item.docId"
            class="result-item"
            shadow="hover"
          >
            <div class="result-title">
              <span v-html="item.title"></span>
            </div>
            <div class="result-summary" v-if="item.highlight || item.content">
              <span v-html="item.highlight || item.content"></span>
            </div>
            <div class="result-meta">
              <el-tag v-if="item.categoryName" size="small" type="info">{{ item.categoryName }}</el-tag>
              <el-tag v-if="item.secretLevel" size="small" :type="(secretLevelType(item.secretLevel) as any)">
                {{ secretLevelName(item.secretLevel) }}
              </el-tag>
              <el-tag
                v-for="tag in (item.tags || [])"
                :key="tag"
                size="small"
                effect="plain"
              >
                {{ tag }}
              </el-tag>
              <span class="meta-item" v-if="item.uploadTime">{{ formatDate(item.uploadTime) }}</span>
              <span class="meta-item" v-if="item.similarity">相似度：{{ (item.similarity * 100).toFixed(1) }}%</span>
              <span class="meta-item" v-else>相关度：{{ (item.score || 0).toFixed(2) }}</span>
            </div>
            <div class="result-actions">
              <el-button link type="primary" size="small" @click="viewDocument(item.docId)">查看</el-button>
            </div>
          </el-card>

          <!-- 分页 -->
          <div class="pagination-area" v-if="totalResults > pageSize">
            <el-pagination
              v-model:current-page="currentPage"
              :page-size="pageSize"
              :total="totalResults"
              layout="prev, pager, next"
              @current-change="handlePageChange"
            />
          </div>
        </div>

        <!-- 无结果提示 -->
        <el-empty
          v-else-if="hasSearched && searchResults.length === 0 && !aiAnswer"
          description="没有找到相关文档"
        />
      </template>

      <!-- 图谱视图 -->
      <template v-if="activeView === 'graph' && hasSearched">
        <GraphView :keyword="searchKeyword" />
      </template>
    </el-card>
  </ContentWrap>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, ChatDotRound, Document } from '@element-plus/icons-vue'
import {
  smartSearch,
  syncIndex,
  type SearchReqVO,
  type SearchResultVO
} from '@/api/search/search'
import GraphView from './components/GraphView.vue'

const router = useRouter()
const route = useRoute()

// 搜索状态
const searchKeyword = ref('')
const searchHistory = ref<string[]>([])
const searchResults = ref<SearchResultVO[]>([])
const hasSearched = ref(false)
const searching = ref(false)
const currentPage = ref(1)
const pageSize = ref(20)
const totalResults = ref(0)

// 视图切换
const activeView = ref<'list' | 'graph'>('list')

// AI 回答状态
const aiAnswer = ref('')
const aiSources = ref<string[]>([])

// 筛选状态
const showFilter = ref(false)
const filterSecretLevel = ref<number | undefined>(undefined)

// 密级映射
const secretLevelMap: Record<number, string> = {
  1: '公开', 2: '内部', 3: '敏感', 4: '重要', 5: '核心'
}
const secretLevelTypeMap: Record<number, string> = {
  1: 'info', 2: '', 3: 'warning', 4: 'danger', 5: 'danger'
}

const secretLevelName = (level: number) => secretLevelMap[level] || '未知'
const secretLevelType = (level: number) => secretLevelTypeMap[level] || 'info'

// 格式化 AI 回答（简单换行处理）
const formatAiAnswer = (text: string) => {
  return text.replace(/\n/g, '<br/>')
}

// 执行搜索（智能搜索：关键词 + AI 回答）
const handleSearch = async () => {
  if (!searchKeyword.value.trim()) {
    return
  }

  searching.value = true
  hasSearched.value = true
  currentPage.value = 1
  aiAnswer.value = ''
  aiSources.value = []

  try {
    const req: SearchReqVO = {
      keyword: searchKeyword.value,
      secretLevel: filterSecretLevel.value,
      pageNum: currentPage.value,
      pageSize: pageSize.value
    }
    const res = await smartSearch(req)

    // AI 回答
    if (res.aiAnswer) {
      aiAnswer.value = res.aiAnswer
      aiSources.value = res.aiSources || []
    }

    // 文档列表
    searchResults.value = res.documents || []
    totalResults.value = res.total || 0
  } catch (e) {
    console.error('搜索失败', e)
    searchResults.value = []
    totalResults.value = 0
  } finally {
    searching.value = false
  }

  // 保存到本地搜索历史
  if (!searchHistory.value.includes(searchKeyword.value)) {
    searchHistory.value.unshift(searchKeyword.value)
    if (searchHistory.value.length > 10) {
      searchHistory.value.pop()
    }
    saveHistoryToStorage()
  }
}

// 翻页
const handlePageChange = async (page: number) => {
  currentPage.value = page
  searching.value = true
  try {
    const req: SearchReqVO = {
      keyword: searchKeyword.value,
      secretLevel: filterSecretLevel.value,
      pageNum: currentPage.value,
      pageSize: pageSize.value
    }
    const res = await smartSearch(req)
    searchResults.value = res.documents || []
    totalResults.value = res.total || 0
  } catch (e) {
    console.error('搜索失败', e)
  } finally {
    searching.value = false
  }
}

// 同步索引
const handleSyncIndex = async () => {
  try {
    const res = await syncIndex('full')
    ElMessage.success(res || '索引同步完成')
  } catch (e) {
    ElMessage.error('索引同步失败')
  }
}

// 继续追问 → 跳转 AI 对话
const goToChat = () => {
  router.push({ path: '/ai/chat', query: { q: searchKeyword.value } })
}

const searchHistoryItem = (keyword: string) => {
  searchKeyword.value = keyword
  handleSearch()
}

const removeHistoryItem = (index: number) => {
  searchHistory.value.splice(index, 1)
  saveHistoryToStorage()
}

const clearHistory = () => {
  searchHistory.value = []
  localStorage.removeItem('document_search_history')
}

const viewDocument = (docId: number) => {
  router.push(`/document/list?highlight=${docId}`)
}

const formatDate = (timeStr: string | number) => {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  return date.toISOString().substring(0, 10)
}

// 本地搜索历史
const saveHistoryToStorage = () => {
  localStorage.setItem('document_search_history', JSON.stringify(searchHistory.value))
}

const loadSearchHistory = () => {
  const history = localStorage.getItem('document_search_history')
  if (history) {
    try {
      searchHistory.value = JSON.parse(history)
    } catch (e) {
      searchHistory.value = []
    }
  }
}

onMounted(() => {
  loadSearchHistory()
  // 支持从首页带关键词跳转过来
  const keyword = route.query.keyword as string
  if (keyword) {
    searchKeyword.value = keyword
    handleSearch()
  }
})
</script>

<style scoped lang="scss">
.search-card {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .search-area {
    margin-bottom: 12px;
  }

  .filter-toggle {
    margin-bottom: 12px;
    text-align: right;
  }

  .view-tabs {
    margin-bottom: 16px;
    display: flex;
    justify-content: center;
  }

  .filter-area {
    margin-bottom: 12px;
    padding: 12px;
    background: #f5f7fa;
    border-radius: 4px;
  }

  .search-history {
    margin-bottom: 20px;
    padding: 15px;
    background: #f5f7fa;
    border-radius: 4px;

    .history-title {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 12px;
      font-size: 14px;
      font-weight: 500;
      color: var(--el-text-color-regular);
    }

    .history-tags {
      display: flex;
      flex-wrap: wrap;
    }
  }

  // AI 回答区域
  .ai-answer-section {
    margin-bottom: 24px;
    border: 1px solid #e4e7ed;
    border-radius: 8px;
    overflow: hidden;

    .ai-answer-header {
      display: flex;
      align-items: center;
      gap: 8px;
      padding: 12px 16px;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: white;
      font-size: 14px;
      font-weight: 500;
    }

    .ai-answer-content {
      padding: 16px;
      background: #fafbfc;

      .ai-answer-text {
        line-height: 1.8;
        font-size: 14px;
        color: var(--el-text-color-primary);
      }

      .ai-sources {
        margin-top: 12px;
        padding-top: 12px;
        border-top: 1px dashed #dcdfe6;
        font-size: 13px;
        color: var(--el-text-color-secondary);
        display: flex;
        align-items: center;
        gap: 6px;
      }
    }

    .ai-answer-actions {
      padding: 8px 16px 12px;
      background: #fafbfc;
      border-top: 1px solid #f0f0f0;
    }
  }

  .search-results {
    .result-count {
      margin-bottom: 15px;
      padding: 10px;
      background: #ecf5ff;
      border-left: 4px solid var(--el-color-primary);
      font-size: 14px;
      color: var(--el-text-color-primary);
    }

    .result-item {
      margin-bottom: 12px;
      cursor: default;
      transition: all 0.3s;
      position: relative;

      &:hover {
        transform: translateX(4px);
      }

      .result-title {
        font-size: 16px;
        font-weight: 500;
        margin-bottom: 8px;
        color: var(--el-color-primary);
        cursor: pointer;

        :deep(em) {
          background-color: #fff4e6;
          padding: 0 2px;
          border-radius: 2px;
          font-style: normal;
          color: #e6a23c;
        }
      }

      .result-summary {
        font-size: 14px;
        color: var(--el-text-color-regular);
        margin-bottom: 10px;
        line-height: 1.6;

        :deep(em) {
          background-color: #fff4e6;
          padding: 0 2px;
          border-radius: 2px;
          font-style: normal;
          color: #e6a23c;
        }
      }

      .result-meta {
        display: flex;
        align-items: center;
        gap: 8px;
        font-size: 12px;
        color: var(--el-text-color-secondary);

        .meta-item {
          display: flex;
          align-items: center;
        }
      }

      .result-actions {
        position: absolute;
        top: 16px;
        right: 16px;
      }
    }

    .pagination-area {
      margin-top: 20px;
      display: flex;
      justify-content: center;
    }
  }
}
</style>

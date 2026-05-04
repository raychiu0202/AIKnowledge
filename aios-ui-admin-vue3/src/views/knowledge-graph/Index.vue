<template>
  <ContentWrap>
    <el-card class="graph-card">
      <template #header>
        <div class="card-header">
          <span>知识图谱</span>
          <div class="header-actions">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索节点"
              size="small"
              clearable
              style="width: 200px"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-button-group>
              <el-button size="small" @click="handleRefresh">
                <el-icon><Refresh /></el-icon>
              </el-button>
              <el-button size="small" @click="handleZoomIn">
                <el-icon><ZoomIn /></el-icon>
              </el-button>
              <el-button size="small" @click="handleZoomOut">
                <el-icon><ZoomOut /></el-icon>
              </el-button>
            </el-button-group>
          </div>
        </div>
      </template>

      <!-- 图谱容器 -->
      <div ref="graphContainer" class="graph-container">
        <div class="graph-placeholder">
          <el-icon :size="60" class="placeholder-icon">
            <Share />
          </el-icon>
          <div class="placeholder-text">知识图谱</div>
          <div class="placeholder-desc">
            暂无图谱数据，请先上传文档并创建知识库
          </div>
        </div>
      </div>
    </el-card>

    <!-- 节点详情面板 -->
    <el-drawer v-model="nodeDetailVisible" title="节点详情" size="400px">
      <div v-if="selectedNode" class="node-detail">
        <div class="detail-item">
          <span class="label">节点ID：</span>
          <span class="value">{{ selectedNode.id }}</span>
        </div>
        <div class="detail-item">
          <span class="label">节点名称：</span>
          <span class="value">{{ selectedNode.name }}</span>
        </div>
        <div class="detail-item">
          <span class="label">节点类型：</span>
          <el-tag size="small">{{ selectedNode.type }}</el-tag>
        </div>
        <div class="detail-item">
          <span class="label">关联数量：</span>
          <span class="value">{{ selectedNode.relationCount || 0 }}</span>
        </div>
        <div v-if="selectedNode.description" class="detail-item">
          <span class="label">描述：</span>
          <div class="value description">{{ selectedNode.description }}</div>
        </div>
      </div>
    </el-drawer>
  </ContentWrap>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { Search, Refresh, ZoomIn, ZoomOut, Share } from '@element-plus/icons-vue'

const graphContainer = ref<HTMLElement>()
const searchKeyword = ref('')
const nodeDetailVisible = ref(false)
const selectedNode = ref<any>(null)

const handleRefresh = () => {
  // TODO: 重新加载图谱数据
  console.log('刷新图谱')
}

const handleZoomIn = () => {
  // TODO: 图谱放大
  console.log('图谱放大')
}

const handleZoomOut = () => {
  // TODO: 图谱缩小
  console.log('图谱缩小')
}

const handleNodeClick = (node: any) => {
  selectedNode.value = node
  nodeDetailVisible.value = true
}
</script>

<style scoped lang="scss">
.graph-card {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .header-actions {
      display: flex;
      align-items: center;
      gap: 12px;
    }
  }

  .graph-container {
    height: 600px;
    background: #f5f7fa;
    border-radius: 4px;
    position: relative;
    overflow: hidden;

    .graph-placeholder {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      height: 100%;
      color: var(--el-text-color-secondary);

      .placeholder-icon {
        margin-bottom: 16px;
        color: var(--el-color-primary);
        opacity: 0.3;
      }

      .placeholder-text {
        font-size: 18px;
        font-weight: 500;
        margin-bottom: 8px;
      }

      .placeholder-desc {
        font-size: 14px;
      }
    }
  }
}

.node-detail {
  .detail-item {
    display: flex;
    margin-bottom: 16px;
    padding-bottom: 16px;
    border-bottom: 1px solid var(--el-border-color-lighter);

    &:last-child {
      border-bottom: none;
    }

    .label {
      min-width: 80px;
      font-weight: 500;
      color: var(--el-text-color-regular);
      margin-right: 12px;
    }

    .value {
      flex: 1;
      color: var(--el-text-color-primary);

      &.description {
        line-height: 1.6;
      }
    }
  }
}
</style>

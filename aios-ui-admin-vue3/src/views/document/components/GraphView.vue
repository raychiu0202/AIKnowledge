<template>
  <div class="graph-view">
    <!-- 统计栏 + 类型筛选 -->
    <div class="graph-toolbar">
      <div class="stats-bar" v-if="stats">
        <span class="stats-title">图谱统计：</span>
        <el-tag
          v-for="(label, type) in entityTypeMap"
          :key="type"
          :color="entityColorMap[type]"
          effect="dark"
          size="small"
          class="stats-tag"
          @click="toggleTypeFilter(type)"
          :class="{ 'stats-tag--dimmed': !enabledTypes.has(type) }"
        >
          {{ label }}({{ stats.nodeTypeCounts?.[type] || 0 }})
        </el-tag>
        <span class="stats-total">共 {{ stats.totalNodes }} 个节点，{{ stats.totalEdges }} 条关系</span>
      </div>
    </div>

    <!-- 路径查询 -->
    <div class="path-query">
      <span class="path-label">路径查询：</span>
      <el-select
        v-model="pathFromId"
        placeholder="选择起始节点"
        filterable
        clearable
        size="small"
        class="path-select"
      >
        <el-option
          v-for="node in allNodes"
          :key="node.id"
          :label="node.name"
          :value="node.id"
        />
      </el-select>
      <span class="path-arrow">→</span>
      <el-select
        v-model="pathToId"
        placeholder="选择目标节点"
        filterable
        clearable
        size="small"
        class="path-select"
      >
        <el-option
          v-for="node in allNodes"
          :key="node.id"
          :label="node.name"
          :value="node.id"
        />
      </el-select>
      <el-button
        type="primary"
        size="small"
        :disabled="!pathFromId || !pathToId"
        :loading="pathLoading"
        @click="queryPath"
      >
        查询最短路径
      </el-button>
      <el-button size="small" @click="clearPath" v-if="pathHighlight">清除高亮</el-button>
    </div>

    <!-- 图谱容器 -->
    <div ref="chartRef" class="graph-chart"></div>

    <!-- 空状态 -->
    <div v-if="!loading && (!allNodes.length)" class="graph-empty">
      <el-empty description="暂无图谱数据">
        <template #image>
          <el-icon :size="60" color="#c0c4cc"><Share /></el-icon>
        </template>
      </el-empty>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="graph-loading">
      <el-icon class="is-loading" :size="32"><Loading /></el-icon>
      <span>加载图谱数据...</span>
    </div>

    <!-- 节点详情抽屉 -->
    <el-drawer
      v-model="drawerVisible"
      :title="drawerTitle"
      size="400px"
      direction="rtl"
    >
      <div class="node-detail" v-if="selectedNode">
        <el-descriptions :column="1" border size="small">
          <el-descriptions-item label="名称">{{ selectedNode.name }}</el-descriptions-item>
          <el-descriptions-item label="类型">
            <el-tag size="small" :color="entityColorMap[selectedNode.entityType]" effect="dark">
              {{ entityTypeMap[selectedNode.entityType] || selectedNode.entityType }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="描述" v-if="selectedNode.description">
            {{ selectedNode.description }}
          </el-descriptions-item>
          <el-descriptions-item label="关联数量">{{ selectedNode.relationCount || 0 }}</el-descriptions-item>
        </el-descriptions>

        <!-- 关联节点 -->
        <div class="neighbor-section" v-if="neighborData.nodes.length">
          <h4>关联节点</h4>
          <el-table :data="neighborData.nodes" size="small" max-height="300">
            <el-table-column prop="name" label="名称" />
            <el-table-column prop="entityType" label="类型" width="80">
              <template #default="{ row }">
                <el-tag
                  size="small"
                  :color="entityColorMap[row.entityType]"
                  effect="dark"
                >
                  {{ entityTypeMap[row.entityType] || row.entityType }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="关系" width="80">
              <template #default="{ row }">
                {{ getRelationLabel(selectedNode.id, row.id) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="60">
              <template #default="{ row }">
                <el-button link type="primary" size="small" @click="focusNode(row.id)">
                  定位
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, onBeforeUnmount, watch, nextTick } from 'vue'
import { Share, Loading } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import echarts from '@/plugins/echarts'
import {
  getVisualizationData,
  getNodeDetail,
  getShortestPath,
  getStats,
  type GraphNodeVO,
  type GraphEdgeVO,
  type GraphStats
} from '@/api/knowledge-graph/graph'

const props = defineProps<{
  keyword?: string
}>()

// 实体类型映射
const entityTypeMap: Record<string, string> = {
  DOCUMENT: '文档',
  PERSON: '人员',
  DEPARTMENT: '部门',
  CONCEPT: '概念',
  MEDIA: '素材',
  CATEGORY: '分类',
  TAG: '标签'
}
const entityColorMap: Record<string, string> = {
  DOCUMENT: '#409EFF',
  PERSON: '#F56C6C',
  DEPARTMENT: '#A0522D',
  CONCEPT: '#9B59B6',
  MEDIA: '#00BCD4',
  CATEGORY: '#E6A23C',
  TAG: '#67C23A'
}

// 数据
const allNodes = ref<GraphNodeVO[]>([])
const allEdges = ref<GraphEdgeVO[]>([])
const stats = ref<GraphStats | null>(null)
const loading = ref(false)

// 类型筛选
const enabledTypes = ref<Set<string>>(new Set(Object.keys(entityTypeMap)))

// 路径查询
const pathFromId = ref<number | null>(null)
const pathToId = ref<number | null>(null)
const pathLoading = ref(false)
const pathHighlight = ref(false)
const pathNodeIds = ref<Set<number>>(new Set())
const pathEdgeKeys = ref<Set<string>>(new Set())

// 节点详情
const drawerVisible = ref(false)
const selectedNode = ref<GraphNodeVO | null>(null)
const neighborData = reactive<{ nodes: GraphNodeVO[]; edges: GraphEdgeVO[] }>({
  nodes: [],
  edges: []
})

// ECharts
const chartRef = ref<HTMLElement>()
let chartInstance: any = null

const drawerTitle = computed(() => {
  if (!selectedNode.value) return ''
  return `${entityTypeMap[selectedNode.value.entityType] || '节点'} - ${selectedNode.value.name}`
})

// 获取关联关系的标签
const getRelationLabel = (sourceId: number, targetId: number): string => {
  const edge = allEdges.value.find(
    (e) => (e.source === sourceId && e.target === targetId) ||
           (e.source === targetId && e.target === sourceId)
  )
  return edge?.relationName || edge?.relationType || ''
}

// 加载图谱数据
const loadData = async () => {
  loading.value = true
  try {
    const types = enabledTypes.value.size < Object.keys(entityTypeMap).length
      ? Array.from(enabledTypes.value)
      : undefined

    const [vizRes, statsRes] = await Promise.all([
      getVisualizationData({
        keyword: props.keyword || undefined,
        entityTypes: types,
        limit: 200
      }),
      getStats()
    ])

    allNodes.value = vizRes.nodes || []
    allEdges.value = vizRes.edges || []
    stats.value = statsRes as unknown as GraphStats || vizRes.stats || null

    await nextTick()
    renderChart()
  } catch (e) {
    console.error('加载图谱数据失败', e)
    ElMessage.error('加载图谱数据失败')
  } finally {
    loading.value = false
  }
}

// 切换类型筛选
const toggleTypeFilter = (type: string) => {
  if (enabledTypes.value.has(type)) {
    if (enabledTypes.value.size <= 1) return
    enabledTypes.value.delete(type)
  } else {
    enabledTypes.value.add(type)
  }
  // 触发重新渲染
  enabledTypes.value = new Set(enabledTypes.value)
  loadData()
}

// 渲染 ECharts 图谱
const renderChart = () => {
  if (!chartRef.value) return

  if (!chartInstance) {
    chartInstance = echarts.init(chartRef.value)
    chartInstance.on('click', (params: any) => {
      if (params.dataType === 'node') {
        handleNodeClick(params.data)
      }
    })
  }

  const categories = Object.keys(entityTypeMap).map((type) => ({
    name: entityTypeMap[type]
  }))

  const typeIndexMap: Record<string, number> = {}
  Object.keys(entityTypeMap).forEach((type, idx) => {
    typeIndexMap[type] = idx
  })

  // 过滤节点
  const filteredNodes = allNodes.value.filter((n) => enabledTypes.value.has(n.entityType))
  const nodeIds = new Set(filteredNodes.map((n) => n.id))

  // 过滤边（两端节点都在筛选结果中）
  const filteredEdges = allEdges.value.filter(
    (e) => nodeIds.has(e.source) && nodeIds.has(e.target)
  )

  // 构建 ECharts 数据
  const echartsNodes = filteredNodes.map((node) => {
    const isPath = pathHighlight.value && pathNodeIds.value.has(node.id)
    return {
      id: String(node.id),
      name: node.name,
      category: typeIndexMap[node.entityType] ?? 0,
      symbolSize: Math.max(20, Math.min(60, (node.relationCount || 1) * 8 + 12)),
      itemStyle: {
        color: node.color || entityColorMap[node.entityType] || '#409EFF',
        borderColor: isPath ? '#ff0' : '#fff',
        borderWidth: isPath ? 3 : 1
      },
      label: {
        show: true,
        fontSize: 11,
        color: '#333'
      },
      _raw: node
    }
  })

  const echartsEdges = filteredEdges.map((edge) => {
    const key = `${edge.source}-${edge.target}`
    const isPath = pathHighlight.value && pathEdgeKeys.value.has(key)
    return {
      source: String(edge.source),
      target: String(edge.target),
      lineStyle: {
        width: isPath ? 3 : Math.max(1, (edge.weight || 1) / 30),
        color: isPath ? '#ff0' : '#aaa',
        curveness: 0.1
      },
      label: {
        show: isPath,
        formatter: edge.relationName || edge.relationType,
        fontSize: 10,
        color: '#666'
      }
    }
  })

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: (params: any) => {
        if (params.dataType === 'node') {
          const raw = params.data._raw as GraphNodeVO
          return `<b>${raw.name}</b><br/>类型：${entityTypeMap[raw.entityType] || raw.entityType}<br/>关联数：${raw.relationCount || 0}`
        }
        if (params.dataType === 'edge') {
          return params.data.label?.formatter || ''
        }
        return ''
      }
    },
    legend: {
      data: categories.map((c) => c.name),
      bottom: 0,
      textStyle: { fontSize: 12 }
    },
    series: [{
      type: 'graph',
      layout: 'force',
      data: echartsNodes,
      links: echartsEdges,
      categories,
      roam: true,
      draggable: true,
      force: {
        repulsion: 250,
        edgeLength: [80, 200],
        gravity: 0.08,
        layoutAnimation: true
      },
      emphasis: {
        focus: 'adjacency',
        lineStyle: { width: 3 }
      },
      edgeSymbol: ['none', 'arrow'],
      edgeSymbolSize: [0, 8],
      animationDuration: 800
    }]
  }

  chartInstance.setOption(option, true)
  chartInstance.resize()
}

// 点击节点 → 显示详情
const handleNodeClick = async (data: any) => {
  const node = data._raw as GraphNodeVO
  if (!node) return

  selectedNode.value = node
  drawerVisible.value = true
  neighborData.nodes = []
  neighborData.edges = []

  try {
    const res = await getNodeDetail(node.id, 1)
    neighborData.nodes = (res.nodes || []).filter((n: GraphNodeVO) => n.id !== node.id)
    neighborData.edges = res.edges || []
  } catch (e) {
    console.error('获取节点详情失败', e)
  }
}

// 路径查询
const queryPath = async () => {
  if (!pathFromId.value || !pathToId.value) return

  pathLoading.value = true
  try {
    const res = await getShortestPath({
      fromNodeId: pathFromId.value,
      toNodeId: pathToId.value,
      maxDepth: 5
    })

    const pathNodes = res.nodes || []
    const pathEdges = res.edges || []

    if (pathNodes.length === 0) {
      ElMessage.info('未找到连接路径')
      return
    }

    // 高亮路径
    pathNodeIds.value = new Set(pathNodes.map((n: GraphNodeVO) => n.id))
    pathEdgeKeys.value = new Set(pathEdges.map((e: GraphEdgeVO) => `${e.source}-${e.target}`))
    pathHighlight.value = true

    // 将路径节点加入当前显示
    const existingIds = new Set(allNodes.value.map((n) => n.id))
    const newNodes = pathNodes.filter((n: GraphNodeVO) => !existingIds.has(n.id))
    const existingEdgeKeys = new Set(allEdges.value.map((e) => `${e.source}-${e.target}`))
    const newEdges = pathEdges.filter((e: GraphEdgeVO) => !existingEdgeKeys.has(`${e.source}-${e.target}`))

    allNodes.value.push(...newNodes)
    allEdges.value.push(...newEdges)

    renderChart()
    ElMessage.success(`找到路径，经过 ${pathNodes.length} 个节点`)
  } catch (e) {
    console.error('路径查询失败', e)
    ElMessage.error('路径查询失败')
  } finally {
    pathLoading.value = false
  }
}

// 清除路径高亮
const clearPath = () => {
  pathHighlight.value = false
  pathNodeIds.value.clear()
  pathEdgeKeys.value.clear()
  pathFromId.value = null
  pathToId.value = null
  renderChart()
}

// 在图谱中定位节点
const focusNode = (nodeId: number) => {
  if (!chartInstance) return
  chartInstance.dispatchAction({
    type: 'highlight',
    seriesIndex: 0,
    dataIndex: allNodes.value.findIndex((n) => n.id === nodeId)
  })
}

// 窗口大小变化
const handleResize = () => {
  chartInstance?.resize()
}

// 监听关键词变化
watch(() => props.keyword, () => {
  loadData()
})

onMounted(() => {
  loadData()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  chartInstance?.dispose()
  chartInstance = null
})
</script>

<style scoped lang="scss">
.graph-view {
  position: relative;
}

.graph-toolbar {
  margin-bottom: 12px;

  .stats-bar {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 6px;

    .stats-title {
      font-size: 13px;
      font-weight: 500;
      color: var(--el-text-color-regular);
    }

    .stats-tag {
      cursor: pointer;
      color: #fff;
      border: none;
      transition: opacity 0.2s;

      &--dimmed {
        opacity: 0.35;
      }
    }

    .stats-total {
      margin-left: 8px;
      font-size: 12px;
      color: var(--el-text-color-secondary);
    }
  }
}

.path-query {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
  padding: 10px 12px;
  background: #f5f7fa;
  border-radius: 4px;

  .path-label {
    font-size: 13px;
    font-weight: 500;
    color: var(--el-text-color-regular);
    white-space: nowrap;
  }

  .path-select {
    width: 180px;
  }

  .path-arrow {
    font-size: 16px;
    color: var(--el-text-color-secondary);
  }
}

.graph-chart {
  width: 100%;
  height: 520px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  background: #fff;
}

.graph-empty {
  display: flex;
  justify-content: center;
  padding: 60px 0;
}

.graph-loading {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  color: var(--el-text-color-secondary);
  font-size: 14px;
  z-index: 10;
}

.node-detail {
  .neighbor-section {
    margin-top: 20px;

    h4 {
      margin-bottom: 10px;
      font-size: 14px;
      font-weight: 500;
    }
  }
}
</style>

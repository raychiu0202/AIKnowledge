<template>
  <ContentWrap>
    <el-tabs v-model="activeTab" type="border-card">
      <!-- Tab 1: 图谱可视化 -->
      <el-tab-pane label="图谱可视化" name="visualization">
        <GraphView />
      </el-tab-pane>

      <!-- Tab 2: 节点管理 -->
      <el-tab-pane label="节点管理" name="nodes">
        <div class="table-toolbar">
          <div class="toolbar-left">
            <el-select v-model="nodeFilterType" placeholder="按类型筛选" clearable size="small" style="width: 150px" @change="loadNodes">
              <el-option v-for="(label, type) in entityTypeMap" :key="type" :label="label" :value="type" />
            </el-select>
            <el-input v-model="nodeSearchKeyword" placeholder="搜索节点名称" clearable size="small" style="width: 200px" @keyup.enter="loadNodes" />
            <el-button type="primary" size="small" @click="loadNodes">搜索</el-button>
          </div>
          <div class="toolbar-right">
            <el-button type="primary" size="small" @click="openNodeDialog()">创建节点</el-button>
            <el-button size="small" @click="handleSyncAll" :loading="syncLoading">全量同步文档</el-button>
          </div>
        </div>

        <el-table :data="nodeList" v-loading="nodeLoading" size="small" stripe border max-height="500">
          <el-table-column prop="id" label="ID" width="70" />
          <el-table-column prop="name" label="名称" min-width="160" show-overflow-tooltip />
          <el-table-column prop="entityType" label="类型" width="90">
            <template #default="{ row }">
              <el-tag size="small" :color="entityColorMap[row.entityType]" effect="dark">
                {{ entityTypeMap[row.entityType] || row.entityType }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="entityId" label="实体ID" width="90" />
          <el-table-column prop="relationCount" label="关联数" width="80" />
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" size="small" @click="openNodeDialog(row)">编辑</el-button>
              <el-button link type="danger" size="small" @click="handleDeleteNode(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 节点创建/编辑弹窗 -->
        <el-dialog v-model="nodeDialogVisible" :title="nodeForm.id ? '编辑节点' : '创建节点'" width="480px" destroy-on-close>
          <el-form :model="nodeForm" label-width="80px" size="small">
            <el-form-item label="实体类型" required>
              <el-select v-model="nodeForm.entityType" placeholder="选择类型" :disabled="!!nodeForm.id">
                <el-option v-for="(label, type) in entityTypeMap" :key="type" :label="label" :value="type" />
              </el-select>
            </el-form-item>
            <el-form-item label="实体ID" required>
              <el-input-number v-model="nodeForm.entityId" :min="1" :disabled="!!nodeForm.id" />
            </el-form-item>
            <el-form-item label="名称" required>
              <el-input v-model="nodeForm.name" placeholder="节点名称" />
            </el-form-item>
            <el-form-item label="属性">
              <el-input v-model="nodeForm.properties" type="textarea" :rows="3" placeholder='JSON格式，如 {"key":"value"}' />
            </el-form-item>
          </el-form>
          <template #footer>
            <el-button size="small" @click="nodeDialogVisible = false">取消</el-button>
            <el-button type="primary" size="small" @click="handleSaveNode" :loading="nodeSaving">确定</el-button>
          </template>
        </el-dialog>
      </el-tab-pane>

      <!-- Tab 3: 关系管理 -->
      <el-tab-pane label="关系管理" name="relations">
        <div class="table-toolbar">
          <div class="toolbar-left">
            <el-select v-model="relationFilterType" placeholder="按关系类型筛选" clearable size="small" style="width: 180px" @change="loadRelations">
              <el-option v-for="(label, type) in relationTypeMap" :key="type" :label="label" :value="type" />
            </el-select>
            <el-button size="small" @click="loadRelations">刷新</el-button>
          </div>
          <div class="toolbar-right">
            <el-button type="primary" size="small" @click="relationDialogVisible = true">创建关系</el-button>
          </div>
        </div>

        <el-table :data="relationList" v-loading="relationLoading" size="small" stripe border max-height="500">
          <el-table-column prop="id" label="ID" width="70" />
          <el-table-column label="起始节点" min-width="140">
            <template #default="{ row }">
              {{ getNodeName(row.source) }}
              <el-tag size="small" style="margin-left: 4px">{{ getNodeType(row.source) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="关系" width="120">
            <template #default="{ row }">
              <el-tag size="small" type="info">{{ relationTypeMap[row.relationType] || row.relationType }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="目标节点" min-width="140">
            <template #default="{ row }">
              {{ getNodeName(row.target) }}
              <el-tag size="small" style="margin-left: 4px">{{ getNodeType(row.target) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="weight" label="权重" width="70" />
          <el-table-column label="操作" width="80" fixed="right">
            <template #default="{ row }">
              <el-button link type="danger" size="small" @click="handleDeleteRelation(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 创建关系弹窗 -->
        <el-dialog v-model="relationDialogVisible" title="创建关系" width="520px" destroy-on-close>
          <el-form :model="relationForm" label-width="80px" size="small">
            <el-form-item label="起始节点">
              <el-select v-model="relationForm.fromNodeId" placeholder="搜索选择起始节点" filterable remote :remote-method="searchNodesForSelect" :loading="nodeSelectLoading" style="width: 100%">
                <el-option v-for="n in nodeSelectList" :key="n.id" :label="`${n.name} (${entityTypeMap[n.entityType] || n.entityType})`" :value="n.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="关系类型" required>
              <el-select v-model="relationForm.relationType" placeholder="选择关系类型" style="width: 100%">
                <el-option v-for="(label, type) in relationTypeMap" :key="type" :label="label" :value="type" />
              </el-select>
            </el-form-item>
            <el-form-item label="目标节点">
              <el-select v-model="relationForm.toNodeId" placeholder="搜索选择目标节点" filterable remote :remote-method="searchNodesForSelect" :loading="nodeSelectLoading" style="width: 100%">
                <el-option v-for="n in nodeSelectList" :key="n.id" :label="`${n.name} (${entityTypeMap[n.entityType] || n.entityType})`" :value="n.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="权重">
              <el-input-number v-model="relationForm.weight" :min="0" :max="1" :step="0.1" :precision="1" />
            </el-form-item>
          </el-form>
          <template #footer>
            <el-button size="small" @click="relationDialogVisible = false">取消</el-button>
            <el-button type="primary" size="small" @click="handleCreateRelation" :loading="relationSaving">确定</el-button>
          </template>
        </el-dialog>
      </el-tab-pane>

      <!-- Tab 4: 批量导入 -->
      <el-tab-pane label="批量导入" name="import">
        <div class="import-section">
          <el-alert type="info" :closable="false" style="margin-bottom: 16px">
            <template #title>CSV格式说明</template>
            <div style="line-height: 1.8; font-size: 13px">
              文件第一行为标题行，格式：<code>fromType,fromId,toType,toId,relationType,weight</code><br />
              示例：<code>DOCUMENT,1,CATEGORY,1,CLASSIFIED,1.0</code><br />
              <b>fromType/toType</b>：DOCUMENT / PERSON / DEPARTMENT / CONCEPT / MEDIA / CATEGORY / TAG<br />
              <b>relationType</b>：AUTHORED / EDITED / VIEWED / DOWNLOADED / BELONGS_TO / REFERENCES / SIMILAR_TO / CONTAINS_MEDIA / MENTIONS / CLASSIFIED
            </div>
          </el-alert>

          <el-upload
            ref="uploadRef"
            :auto-upload="false"
            :limit="1"
            accept=".csv,.txt"
            :on-change="handleFileChange"
            :on-exceed="() => ElMessage.warning('只能上传一个文件')"
            drag
          >
            <el-icon :size="40" style="color: #c0c4cc"><UploadFilled /></el-icon>
            <div style="margin-top: 8px">拖拽或点击上传 CSV 文件</div>
          </el-upload>

          <el-button type="primary" style="margin-top: 16px" :loading="importLoading" @click="handleImport" :disabled="!importFile">
            开始导入
          </el-button>

          <!-- 导入结果 -->
          <el-result v-if="importResult" :icon="importResult.failedRelations > 0 ? 'warning' : 'success'" style="margin-top: 16px">
            <template #title>
              导入完成：成功 {{ importResult.successRelations }} 条，失败 {{ importResult.failedRelations }} 条
            </template>
            <template #sub-title v-if="importResult.errors?.length">
              <div style="text-align: left; max-height: 200px; overflow-y: auto; font-size: 12px">
                <div v-for="(err, i) in importResult.errors" :key="i" style="color: #f56c6c">{{ err }}</div>
              </div>
            </template>
          </el-result>
        </div>
      </el-tab-pane>
    </el-tabs>
  </ContentWrap>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { UploadFilled } from '@element-plus/icons-vue'
import GraphView from '@/views/document/components/GraphView.vue'
import {
  searchNodes,
  getVisualizationData,
  createOrUpdateNode,
  deleteNode,
  createRelation,
  deleteRelation,
  importRelations,
  syncAllDocuments,
  type GraphNodeVO,
  type GraphEdgeVO
} from '@/api/knowledge-graph/graph'

const activeTab = ref('visualization')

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
const relationTypeMap: Record<string, string> = {
  AUTHORED: '创作',
  EDITED: '编辑',
  VIEWED: '查看',
  DOWNLOADED: '下载',
  BELONGS_TO: '隶属',
  REFERENCES: '引用',
  SIMILAR_TO: '相似',
  CONTAINS_MEDIA: '包含素材',
  MENTIONS: '提及',
  CLASSIFIED: '分类归属'
}

// ==================== 节点管理 ====================
const nodeList = ref<GraphNodeVO[]>([])
const nodeLoading = ref(false)
const nodeFilterType = ref('')
const nodeSearchKeyword = ref('')
const nodeDialogVisible = ref(false)
const nodeSaving = ref(false)
const nodeForm = ref<{ id?: number; entityType: string; entityId: number; name: string; properties: string }>({
  entityType: 'CONCEPT',
  entityId: Date.now(),
  name: '',
  properties: ''
})

const loadNodes = async () => {
  nodeLoading.value = true
  try {
    const res = await searchNodes({
      keyword: nodeSearchKeyword.value || ' ',
      entityTypes: nodeFilterType.value ? [nodeFilterType.value] : undefined,
      limit: 200
    })
    nodeList.value = (res as any) || []
  } catch (e) {
    console.error('加载节点失败', e)
  } finally {
    nodeLoading.value = false
  }
}

const openNodeDialog = (row?: GraphNodeVO) => {
  if (row) {
    nodeForm.value = {
      id: row.id,
      entityType: row.entityType,
      entityId: row.entityId,
      name: row.name,
      properties: row.properties ? JSON.stringify(row.properties) : ''
    }
  } else {
    nodeForm.value = { entityType: 'CONCEPT', entityId: Date.now(), name: '', properties: '' }
  }
  nodeDialogVisible.value = true
}

const handleSaveNode = async () => {
  if (!nodeForm.value.entityType || !nodeForm.value.name) {
    ElMessage.warning('请填写必填字段')
    return
  }
  nodeSaving.value = true
  try {
    await createOrUpdateNode({
      entityType: nodeForm.value.entityType,
      entityId: nodeForm.value.entityId,
      name: nodeForm.value.name,
      properties: nodeForm.value.properties || undefined
    })
    ElMessage.success(nodeForm.value.id ? '更新成功' : '创建成功')
    nodeDialogVisible.value = false
    loadNodes()
  } catch (e) {
    console.error('保存节点失败', e)
    ElMessage.error('保存失败')
  } finally {
    nodeSaving.value = false
  }
}

const handleDeleteNode = async (row: GraphNodeVO) => {
  try {
    await ElMessageBox.confirm(`确定删除节点「${row.name}」及其所有关系？`, '确认删除', { type: 'warning' })
    await deleteNode(row.entityType, row.entityId)
    ElMessage.success('删除成功')
    loadNodes()
  } catch { /* cancelled */ }
}

const syncLoading = ref(false)
const handleSyncAll = async () => {
  syncLoading.value = true
  try {
    await syncAllDocuments()
    ElMessage.success('同步完成')
    loadNodes()
  } catch (e) {
    console.error('同步失败', e)
    ElMessage.error('同步失败')
  } finally {
    syncLoading.value = false
  }
}

// ==================== 关系管理 ====================
const relationList = ref<any[]>([])
const allNodesMap = ref<Map<number, GraphNodeVO>>(new Map())
const relationLoading = ref(false)
const relationFilterType = ref('')
const relationDialogVisible = ref(false)
const relationSaving = ref(false)
const relationForm = ref({ fromNodeId: null as number | null, toNodeId: null as number | null, relationType: 'REFERENCES', weight: 1.0 })
const nodeSelectList = ref<GraphNodeVO[]>([])
const nodeSelectLoading = ref(false)

const loadRelations = async () => {
  relationLoading.value = true
  try {
    const res = await getVisualizationData({
      relationTypes: relationFilterType.value ? [relationFilterType.value] : undefined,
      limit: 500
    })
    const vizData = res as any
    relationList.value = (vizData.edges || []).map((e: GraphEdgeVO) => ({
      ...e,
      id: e.source * 100000 + e.target // composite ID for display
    }))
    // Build nodes map
    const map = new Map<number, GraphNodeVO>()
    for (const n of vizData.nodes || []) {
      map.set(n.id, n)
    }
    allNodesMap.value = map
  } catch (e) {
    console.error('加载关系失败', e)
  } finally {
    relationLoading.value = false
  }
}

const getNodeName = (id: number) => allNodesMap.value.get(id)?.name || `#${id}`
const getNodeType = (id: number) => entityTypeMap[allNodesMap.value.get(id)?.entityType || ''] || ''

const searchNodesForSelect = async (query: string) => {
  if (!query) return
  nodeSelectLoading.value = true
  try {
    const res = await searchNodes({ keyword: query, limit: 20 })
    nodeSelectList.value = (res as any) || []
  } finally {
    nodeSelectLoading.value = false
  }
}

const handleCreateRelation = async () => {
  if (!relationForm.value.fromNodeId || !relationForm.value.toNodeId || !relationForm.value.relationType) {
    ElMessage.warning('请完整填写关系信息')
    return
  }
  const fromNode = allNodesMap.value.get(relationForm.value.fromNodeId) || nodeSelectList.value.find(n => n.id === relationForm.value.fromNodeId)
  const toNode = allNodesMap.value.get(relationForm.value.toNodeId) || nodeSelectList.value.find(n => n.id === relationForm.value.toNodeId)
  if (!fromNode || !toNode) {
    ElMessage.warning('请选择有效节点')
    return
  }
  relationSaving.value = true
  try {
    await createRelation({
      fromEntityType: fromNode.entityType,
      fromEntityId: fromNode.entityId,
      toEntityType: toNode.entityType,
      toEntityId: toNode.entityId,
      relationType: relationForm.value.relationType,
      weight: relationForm.value.weight
    })
    ElMessage.success('创建成功')
    relationDialogVisible.value = false
    loadRelations()
  } catch (e) {
    console.error('创建关系失败', e)
    ElMessage.error('创建失败')
  } finally {
    relationSaving.value = false
  }
}

const handleDeleteRelation = async (row: any) => {
  try {
    await ElMessageBox.confirm('确定删除此关系？', '确认删除', { type: 'warning' })
    await deleteRelation(row.id)
    ElMessage.success('删除成功')
    loadRelations()
  } catch { /* cancelled */ }
}

// ==================== 批量导入 ====================
const uploadRef = ref()
const importFile = ref<File | null>(null)
const importLoading = ref(false)
const importResult = ref<any>(null)

const handleFileChange = (file: any) => {
  importFile.value = file.raw
  importResult.value = null
}

const handleImport = async () => {
  if (!importFile.value) return
  importLoading.value = true
  try {
    const res = await importRelations(importFile.value)
    importResult.value = (res as any) || {}
    ElMessage.success('导入完成')
  } catch (e) {
    console.error('导入失败', e)
    ElMessage.error('导入失败')
  } finally {
    importLoading.value = false
  }
}

// ==================== 生命周期 ====================
watch(activeTab, (tab) => {
  if (tab === 'nodes') loadNodes()
  if (tab === 'relations') loadRelations()
})

onMounted(() => {
  // visualization tab auto-loads via GraphView
})
</script>

<style scoped lang="scss">
.table-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;

  .toolbar-left {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .toolbar-right {
    display: flex;
    align-items: center;
    gap: 8px;
  }
}

.import-section {
  max-width: 700px;
  padding: 16px 0;
}

code {
  background: #f5f7fa;
  padding: 2px 6px;
  border-radius: 3px;
  font-size: 12px;
  color: #303133;
}
</style>

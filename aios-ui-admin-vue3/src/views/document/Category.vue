<template>
  <ContentWrap>
    <el-card class="category-card">
      <template #header>
        <div class="card-header">
          <div class="card-title">
            <el-icon class="title-icon"><FolderOpened /></el-icon>
            <span>文档分类管理</span>
          </div>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增分类
          </el-button>
        </div>
      </template>

      <!-- 树形分类展示 -->
      <el-tree
        ref="treeRef"
        :data="categoryTree"
        :props="defaultProps"
        node-key="id"
        highlight-current
        :expand-on-click-node="false"
        :check-strictly="false"
        :check-on-click-node="false"
        default-expand-all
      >
        <template #default="{ node, data }">
          <div class="custom-tree-node">
            <div class="node-left">
              <el-icon class="node-icon" :class="{ 'is-folder': !node.isLeaf }">
                <FolderOpened v-if="!node.isLeaf && node.expanded" />
                <Folder v-else-if="!node.isLeaf" />
                <span v-else class="leaf-dot"></span>
              </el-icon>
              <span class="node-label">{{ data.name }}</span>
              <el-tag
                v-if="data.children && data.children.length"
                size="small"
                round
                type="info"
                class="node-count"
              >{{ data.children.length }}</el-tag>
            </div>
            <div class="node-actions">
              <el-tooltip content="新增子分类" placement="top" :show-after="300">
                <el-button link type="primary" @click.stop="handleAddChild(data)" size="small" class="action-btn">
                  <el-icon><Plus /></el-icon>
                </el-button>
              </el-tooltip>
              <el-tooltip content="编辑" placement="top" :show-after="300">
                <el-button link type="primary" @click.stop="handleEdit(data)" size="small" class="action-btn">
                  <el-icon><EditPen /></el-icon>
                </el-button>
              </el-tooltip>
              <el-tooltip content="删除" placement="top" :show-after="300">
                <el-button link type="danger" @click.stop="handleDelete(data)" size="small" class="action-btn">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </el-tooltip>
            </div>
          </div>
        </template>
      </el-tree>

      <!-- 空状态 -->
      <el-empty v-if="categoryTree.length === 0 && !loading" description="暂无分类数据" />
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
    >
      <el-form :model="form" :rules="formRules" label-width="100px" ref="formRef">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="上级分类" prop="parentId">
          <el-tree-select
            v-model="form.parentId"
            :data="categoryTreeForSelect"
            :props="defaultProps"
            check-strictly
            clearable
            placeholder="请选择上级分类（留空为一级分类）"
          />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" :min="0" controls-position="right" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入描述"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </ContentWrap>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { Folder, FolderOpened, Plus, EditPen, Delete } from '@element-plus/icons-vue'
import {
  getCategoryTree,
  createCategory,
  updateCategory,
  deleteCategory,
  type DocumentCategoryVO
} from '@/api/document/document'

const treeRef = ref()
const formRef = ref<FormInstance>()
const dialogVisible = ref(false)
const dialogTitle = ref('新增分类')
const loading = ref(false)
const submitLoading = ref(false)
const categoryTree = ref<DocumentCategoryVO[]>([])

const form = reactive({
  id: undefined as number | undefined,
  name: '',
  parentId: 0,
  sort: 0,
  description: ''
})

const defaultProps = {
  children: 'children',
  label: 'name',
  value: 'id'
}

// 用于上级分类选择的树（增加一个"无"选项代表根分类）
const categoryTreeForSelect = computed(() => {
  return [
    { id: 0, name: '无（一级分类）', children: [] },
    ...categoryTree.value
  ]
})

const formRules: FormRules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
}

// 从API加载分类树
const loadCategoryTree = async () => {
  loading.value = true
  try {
    const data = await getCategoryTree()
    categoryTree.value = data || []
  } catch (e) {
    console.error('加载分类树失败', e)
    ElMessage.error('加载分类数据失败')
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  dialogTitle.value = '新增分类'
  form.id = undefined
  form.name = ''
  form.parentId = 0
  form.sort = 0
  form.description = ''
  dialogVisible.value = true
}

const handleAddChild = (data: DocumentCategoryVO) => {
  dialogTitle.value = '新增子分类'
  form.id = undefined
  form.name = ''
  form.parentId = data.id
  form.sort = 0
  form.description = ''
  dialogVisible.value = true
}

const handleEdit = (data: DocumentCategoryVO) => {
  dialogTitle.value = '编辑分类'
  form.id = data.id
  form.name = data.name
  form.parentId = data.parentId
  form.sort = data.sort
  form.description = data.description || ''
  dialogVisible.value = true
}

const handleDelete = async (data: DocumentCategoryVO) => {
  try {
    await ElMessageBox.confirm(`确定要删除分类"${data.name}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteCategory(data.id)
    ElMessage.success('删除成功')
    await loadCategoryTree()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        if (form.id) {
          await updateCategory({
            id: form.id,
            name: form.name,
            parentId: form.parentId,
            sort: form.sort,
            description: form.description
          })
          ElMessage.success('更新成功')
        } else {
          await createCategory({
            name: form.name,
            parentId: form.parentId,
            sort: form.sort,
            description: form.description
          })
          ElMessage.success('新增成功')
        }
        dialogVisible.value = false
        await loadCategoryTree()
      } catch (e) {
        console.error('保存分类失败', e)
        ElMessage.error('保存失败')
      } finally {
        submitLoading.value = false
      }
    }
  })
}

onMounted(() => {
  loadCategoryTree()
})
</script>

<style scoped lang="scss">
.category-card {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .card-title {
      display: flex;
      align-items: center;
      gap: 8px;

      .title-icon {
        font-size: 20px;
        color: #e6a23c;
      }

      span {
        font-size: 16px;
        font-weight: 600;
      }
    }
  }

  .custom-tree-node {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding-right: 4px;

    .node-left {
      display: flex;
      align-items: center;
      gap: 6px;
      overflow: hidden;
    }

    .node-icon {
      font-size: 16px;
      color: #909399;
      flex-shrink: 0;
      transition: color 0.2s;

      &.is-folder {
        color: #e6a23c;
      }

      .leaf-dot {
        display: inline-block;
        width: 6px;
        height: 6px;
        border-radius: 50%;
        background: #c0c4cc;
      }
    }

    .node-label {
      font-size: 14px;
      color: var(--el-text-color-primary);
    }

    .node-count {
      font-size: 11px;
      line-height: 1;
      padding: 0 6px;
      height: 18px;
    }

    .node-actions {
      display: none;
      align-items: center;
      gap: 2px;

      .action-btn {
        width: 28px;
        height: 28px;
        border-radius: 6px;
        font-size: 15px;
        transition: background 0.15s;

        &:hover {
          background: rgba(0, 0, 0, 0.06);
        }
      }
    }
  }

  :deep(.el-tree) {
    --el-tree-node-content-height: 38px;
  }

  :deep(.el-tree-node__content) {
    border-radius: 6px;
    margin: 2px 0;
    padding-left: 8px !important;
    transition: background-color 0.15s;

    &:hover {
      background-color: #f5f7fa;

      .node-actions {
        display: flex;
      }
    }
  }

  :deep(.el-tree-node.is-current > .el-tree-node__content) {
    background-color: #ecf5ff;
  }

  :deep(.el-tree-node__expand-icon) {
    font-size: 14px;
    color: #c0c4cc;
  }
}
</style>

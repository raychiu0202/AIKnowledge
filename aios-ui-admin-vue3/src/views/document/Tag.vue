<template>
  <ContentWrap>
    <el-card class="tag-card">
      <template #header>
        <div class="card-header">
          <span>文档标签管理</span>
          <div>
            <el-input
              v-model="searchName"
              placeholder="搜索标签名称"
              style="width: 200px; margin-right: 12px"
              clearable
              @clear="loadTagList"
              @keyup.enter="loadTagList"
            />
            <el-button type="primary" @click="handleAdd" size="small">
              新增标签
            </el-button>
          </div>
        </div>
      </template>

      <!-- 标签列表 -->
      <el-table :data="tagList" border style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="标签名称" min-width="150">
          <template #default="{ row }">
            <el-tag :color="row.color" effect="dark" style="border: none">
              {{ row.name }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="color" label="标签颜色" width="150">
          <template #default="{ row }">
            <div class="color-cell">
              <span
                class="color-preview"
                :style="{ backgroundColor: row.color }"
              ></span>
              <span>{{ row.color }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="success">正常</el-tag>
            <el-tag v-else type="info">停用</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)" size="small">
              编辑
            </el-button>
            <el-button link type="danger" @click="handleDelete(row)" size="small">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
    >
      <el-form :model="form" :rules="formRules" label-width="100px" ref="formRef">
        <el-form-item label="标签名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入标签名称" />
        </el-form-item>
        <el-form-item label="标签颜色" prop="color">
          <el-color-picker v-model="form.color" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" :min="0" controls-position="right" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="0">正常</el-radio>
            <el-radio :label="1">停用</el-radio>
          </el-radio-group>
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import {
  getTagList,
  createTag,
  updateTag,
  deleteTag
} from '@/api/document/document'

const formRef = ref<FormInstance>()
const dialogVisible = ref(false)
const dialogTitle = ref('新增标签')
const loading = ref(false)
const submitLoading = ref(false)
const searchName = ref('')
const tagList = ref<any[]>([])
const form = reactive({
  id: undefined as number | undefined,
  name: '',
  color: '#1890ff',
  sort: 0,
  status: 0
})

const formRules: FormRules = {
  name: [{ required: true, message: '请输入标签名称', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

const loadTagList = async () => {
  loading.value = true
  try {
    const data = await getTagList({ name: searchName.value || undefined })
    tagList.value = data || []
  } catch (e) {
    console.error('Failed to load tags', e)
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  form.id = undefined
  form.name = ''
  form.color = '#1890ff'
  form.sort = 0
  form.status = 0
}

const handleAdd = () => {
  resetForm()
  dialogTitle.value = '新增标签'
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  resetForm()
  dialogTitle.value = '编辑标签'
  form.id = row.id
  form.name = row.name
  form.color = row.color
  form.sort = row.sort
  form.status = row.status
  dialogVisible.value = true
}

const handleDelete = async (row: any) => {
  try {
    await ElMessageBox.confirm(`确定要删除标签"${row.name}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteTag(row.id)
    ElMessage.success('删除成功')
    await loadTagList()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      if (form.id) {
        await updateTag({
          id: form.id,
          name: form.name,
          color: form.color,
          sort: form.sort,
          status: form.status
        })
        ElMessage.success('更新成功')
      } else {
        await createTag({
          name: form.name,
          color: form.color,
          sort: form.sort,
          status: form.status
        })
        ElMessage.success('新增成功')
      }
      dialogVisible.value = false
      await loadTagList()
    } catch (e) {
      ElMessage.error(form.id ? '更新失败' : '新增失败')
    } finally {
      submitLoading.value = false
    }
  })
}

onMounted(() => {
  loadTagList()
})
</script>

<style scoped lang="scss">
.tag-card {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .color-cell {
    display: flex;
    align-items: center;
    gap: 8px;

    .color-preview {
      width: 20px;
      height: 20px;
      border-radius: 4px;
      border: 1px solid var(--el-border-color);
      display: inline-block;
    }
  }
}
</style>

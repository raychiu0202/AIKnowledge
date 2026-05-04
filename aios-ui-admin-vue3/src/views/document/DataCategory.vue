<template>
  <ContentWrap>
    <el-card>
      <template #header>
        <div class="card-header">
          <div>
            <span>数据分类管理</span>
            <el-tag type="info" size="small" style="margin-left: 8px;">GB/T 43697-2024 合规维度</el-tag>
          </div>
          <el-button type="primary" @click="handleAdd" size="small">新增分类</el-button>
        </div>
      </template>

      <el-alert
        type="info"
        :closable="false"
        show-icon
        style="margin-bottom: 16px;"
      >
        <template #title>
          <span>「数据分类」用于合规管理，按数据性质分类（如个人信息类、商业秘密类）；「文档分类」用于内容组织，按主题归属分类（如技术文档、产品手册）。两者独立管理。</span>
        </template>
      </el-alert>

      <el-table :data="categoryList" border v-loading="loading" stripe>
        <el-table-column prop="name" label="分类名称" width="150" />
        <el-table-column prop="code" label="分类编码" width="160" />
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column label="默认密级" width="120" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.defaultSecretLevel" size="small" effect="dark" style="border: none;">
              {{ getLevelName(row.defaultSecretLevel) }}
            </el-tag>
            <span v-else style="color: #999">未设置</span>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : 'danger'" size="small">
              {{ row.status === 0 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" align="center">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)" size="small">编辑</el-button>
            <el-button link :type="row.status === 0 ? 'warning' : 'success'" @click="handleToggleStatus(row)" size="small">
              {{ row.status === 0 ? '停用' : '启用' }}
            </el-button>
            <el-button link type="danger" @click="handleDelete(row)" size="small">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="550px">
      <el-form :model="form" :rules="formRules" label-width="120px" ref="formRef">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" placeholder="如：个人信息类、商业秘密类" />
        </el-form-item>
        <el-form-item label="分类编码" prop="code">
          <el-input v-model="form.code" placeholder="如：PERSONAL_INFO" :disabled="!!form.id" />
        </el-form-item>
        <el-form-item label="分类描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="描述该数据分类包含的数据类型" />
        </el-form-item>
        <el-form-item label="默认建议密级" prop="defaultSecretLevel">
          <el-select v-model="form.defaultSecretLevel" placeholder="请选择" clearable style="width: 100%">
            <el-option
              v-for="lv in levelList"
              :key="lv.level"
              :label="lv.name"
              :value="lv.level"
            >
              <span style="display: flex; align-items: center; gap: 6px;">
                <span style="width: 12px; height: 12px; border-radius: 2px; display: inline-block;" :style="{ backgroundColor: lv.color }"></span>
                {{ lv.name }}
              </span>
            </el-option>
          </el-select>
          <div style="font-size: 12px; color: #999; margin-top: 4px;">该分类下文档的默认建议密级等级</div>
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" :min="0" controls-position="right" />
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
  getDataCategoryList,
  createDataCategory,
  updateDataCategory,
  deleteDataCategory,
  getClassifyLevelList,
  type DataCategoryVO,
  type ClassifyLevelVO
} from '@/api/classify/classify'

const formRef = ref<FormInstance>()
const dialogVisible = ref(false)
const dialogTitle = ref('新增数据分类')
const loading = ref(false)
const submitLoading = ref(false)
const categoryList = ref<DataCategoryVO[]>([])
const levelList = ref<ClassifyLevelVO[]>([])

const form = reactive({
  id: undefined as number | undefined,
  name: '',
  code: '',
  description: '',
  defaultSecretLevel: undefined as number | undefined,
  sort: 0
})

const formRules: FormRules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入分类编码', trigger: 'blur' }]
}

const getLevelName = (level: number) => {
  const lv = levelList.value.find(l => l.level === level)
  return lv?.name || `${level}级`
}

const loadCategoryList = async () => {
  loading.value = true
  try {
    const data = await getDataCategoryList()
    categoryList.value = (data || []).sort((a, b) => a.sort - b.sort)
  } catch (e) {
    console.error('加载数据分类失败', e)
    ElMessage.error('加载数据分类失败')
  } finally {
    loading.value = false
  }
}

const loadLevelList = async () => {
  try {
    levelList.value = await getClassifyLevelList() || []
  } catch (e) {
    console.error('加载分级标准失败', e)
  }
}

const handleAdd = () => {
  dialogTitle.value = '新增数据分类'
  form.id = undefined
  form.name = ''
  form.code = ''
  form.description = ''
  form.defaultSecretLevel = undefined
  form.sort = 0
  dialogVisible.value = true
}

const handleEdit = (row: DataCategoryVO) => {
  dialogTitle.value = '编辑数据分类'
  form.id = row.id
  form.name = row.name
  form.code = row.code
  form.description = row.description || ''
  form.defaultSecretLevel = row.defaultSecretLevel
  form.sort = row.sort
  dialogVisible.value = true
}

const handleToggleStatus = async (row: DataCategoryVO) => {
  try {
    await updateDataCategory({ id: row.id, status: row.status === 0 ? 1 : 0 })
    ElMessage.success(row.status === 0 ? '已停用' : '已启用')
    await loadCategoryList()
  } catch {
    ElMessage.error('操作失败')
  }
}

const handleDelete = async (row: DataCategoryVO) => {
  try {
    await ElMessageBox.confirm(`确定要删除数据分类"${row.name}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteDataCategory(row.id)
    ElMessage.success('删除成功')
    await loadCategoryList()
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
          await updateDataCategory({
            id: form.id,
            name: form.name,
            description: form.description,
            defaultSecretLevel: form.defaultSecretLevel,
            sort: form.sort
          })
          ElMessage.success('更新成功')
        } else {
          await createDataCategory({
            name: form.name,
            code: form.code,
            description: form.description,
            defaultSecretLevel: form.defaultSecretLevel,
            sort: form.sort
          })
          ElMessage.success('新增成功')
        }
        dialogVisible.value = false
        await loadCategoryList()
      } catch (e) {
        console.error('保存失败', e)
        ElMessage.error('保存失败')
      } finally {
        submitLoading.value = false
      }
    }
  })
}

onMounted(() => {
  loadCategoryList()
  loadLevelList()
})
</script>

<style scoped lang="scss">
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>

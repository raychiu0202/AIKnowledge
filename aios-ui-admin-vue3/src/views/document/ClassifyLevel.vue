<template>
  <ContentWrap>
    <el-card>
      <template #header>
        <div class="card-header">
          <span>分级标准管理</span>
          <el-button type="primary" @click="handleAdd" size="small">新增标准</el-button>
        </div>
      </template>

      <el-table :data="levelList" border v-loading="loading" stripe>
        <el-table-column prop="level" label="等级" width="80" align="center" />
        <el-table-column prop="name" label="等级名称" width="120">
          <template #default="{ row }">
            <el-tag :color="row.color" effect="dark" style="border: none;">{{ row.name }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="color" label="颜色" width="100">
          <template #default="{ row }">
            <div style="display: flex; align-items: center; gap: 8px;">
              <span :style="{ width: '20px', height: '20px', borderRadius: '4px', backgroundColor: row.color, display: 'inline-block' }"></span>
              <span>{{ row.color }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="150" show-overflow-tooltip />
        <el-table-column label="保护措施" min-width="250">
          <template #default="{ row }">
            <template v-if="row.protectionMeasures">
              <el-tag
                v-for="m in getMeasureTags(row.protectionMeasures)"
                :key="m.value"
                size="small"
                :type="m.tagType"
                style="margin: 2px;"
              >
                {{ m.icon }} {{ m.label }}
              </el-tag>
            </template>
            <span v-else style="color: #999">无</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : 'danger'" size="small">
              {{ row.status === 0 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" align="center">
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
      <el-form :model="form" :rules="formRules" label-width="110px" ref="formRef">
        <el-form-item label="等级名称" prop="name">
          <el-input v-model="form.name" placeholder="如：公开、内部、敏感" />
        </el-form-item>
        <el-form-item label="等级数值" prop="level">
          <el-input-number v-model="form.level" :min="1" :max="10" controls-position="right" :disabled="!!form.id" />
        </el-form-item>
        <el-form-item label="颜色" prop="color">
          <el-color-picker v-model="form.color" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="等级描述" />
        </el-form-item>
        <el-form-item label="保护措施" prop="protectionMeasures">
          <div style="display: flex; flex-wrap: wrap; gap: 8px;">
            <el-check-tag
              v-for="m in measureOptions"
              :key="m.value"
              :checked="isMeasureChecked(m.value)"
              @change="toggleMeasure(m.value)"
              style="padding: 6px 14px;"
            >
              {{ m.icon }} {{ m.label }}
            </el-check-tag>
          </div>
          <div style="margin-top: 8px; font-size: 12px; color: #909399;">
            已选择 {{ checkedMeasures.length }} 项保护措施
          </div>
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
  getClassifyLevelList,
  createClassifyLevel,
  updateClassifyLevel,
  deleteClassifyLevel,
  type ClassifyLevelVO
} from '@/api/classify/classify'

const formRef = ref<FormInstance>()
const dialogVisible = ref(false)
const dialogTitle = ref('新增分级标准')
const loading = ref(false)
const submitLoading = ref(false)
const levelList = ref<ClassifyLevelVO[]>([])

const form = reactive({
  id: undefined as number | undefined,
  name: '',
  level: 1,
  color: '#1890ff',
  description: '',
  protectionMeasures: '',
  sort: 0
})

// 保护措施选项（GB/T 43697 标准对齐）
const measureOptions = [
  { value: 'BASIC_AUDIT', label: '基本审计', icon: '📋', tagType: 'info' },
  { value: 'ACCESS_CONTROL', label: '访问控制', icon: '🔒', tagType: '' },
  { value: 'WATERMARK', label: '水印', icon: '💧', tagType: 'warning' },
  { value: 'ENCRYPT', label: '加密', icon: '🔐', tagType: 'danger' },
  { value: 'DOWNLOAD_LIMIT', label: '下载限制', icon: '🚫', tagType: 'warning' },
  { value: 'ENHANCED_AUDIT', label: '加强审计', icon: '📊', tagType: 'success' },
  { value: 'ANONYMIZE', label: '脱敏', icon: '🎭', tagType: 'danger' },
  { value: 'LEAK_WARNING', label: '泄露预警', icon: '🚨', tagType: 'danger' }
]

const checkedMeasures = ref<string[]>([])

const isMeasureChecked = (value: string) => checkedMeasures.value.includes(value)

const toggleMeasure = (value: string) => {
  const idx = checkedMeasures.value.indexOf(value)
  if (idx >= 0) {
    checkedMeasures.value.splice(idx, 1)
  } else {
    checkedMeasures.value.push(value)
  }
  // 同步到 form.protectionMeasures
  form.protectionMeasures = JSON.stringify(checkedMeasures.value)
}

const getMeasureTags = (json: string) => {
  try {
    const values = JSON.parse(json)
    return values
      .map((v: string) => measureOptions.find(m => m.value === v) || { value: v, label: v, icon: '', tagType: 'info' })
  } catch {
    // 兼容旧格式（纯文本数组如 ["访问控制","加密传输"]）
    try {
      return JSON.parse(json).map((v: string) => ({ value: v, label: v, icon: '', tagType: 'info' }))
    } catch {
      return []
    }
  }
}

const formRules: FormRules = {
  name: [{ required: true, message: '请输入等级名称', trigger: 'blur' }],
  level: [{ required: true, message: '请输入等级数值', trigger: 'blur' }]
}

const formatMeasures = (json: string) => {
  try {
    return JSON.parse(json).join('、')
  } catch {
    return json
  }
}

const loadLevelList = async () => {
  loading.value = true
  try {
    const data = await getClassifyLevelList()
    levelList.value = (data || []).sort((a, b) => a.level - b.level)
  } catch (e) {
    console.error('加载分级标准失败', e)
    ElMessage.error('加载分级标准失败')
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  dialogTitle.value = '新增分级标准'
  form.id = undefined
  form.name = ''
  form.level = 1
  form.color = '#1890ff'
  form.description = ''
  form.protectionMeasures = ''
  form.sort = 0
  checkedMeasures.value = []
  dialogVisible.value = true
}

const handleEdit = (row: ClassifyLevelVO) => {
  dialogTitle.value = '编辑分级标准'
  form.id = row.id
  form.name = row.name
  form.level = row.level
  form.color = row.color
  form.description = row.description || ''
  form.protectionMeasures = row.protectionMeasures || ''
  form.sort = row.sort
  // 解析保护措施到 checkedMeasures
  try {
    checkedMeasures.value = JSON.parse(form.protectionMeasures)
  } catch {
    checkedMeasures.value = []
  }
  dialogVisible.value = true
}

const handleToggleStatus = async (row: ClassifyLevelVO) => {
  try {
    await updateClassifyLevel({ id: row.id, status: row.status === 0 ? 1 : 0 })
    ElMessage.success(row.status === 0 ? '已停用' : '已启用')
    await loadLevelList()
  } catch {
    ElMessage.error('操作失败')
  }
}

const handleDelete = async (row: ClassifyLevelVO) => {
  try {
    await ElMessageBox.confirm(`确定要删除分级标准"${row.name}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteClassifyLevel(row.id)
    ElMessage.success('删除成功')
    await loadLevelList()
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
          await updateClassifyLevel({
            id: form.id,
            name: form.name,
            color: form.color,
            description: form.description,
            protectionMeasures: form.protectionMeasures,
            sort: form.sort
          })
          ElMessage.success('更新成功')
        } else {
          await createClassifyLevel({
            name: form.name,
            level: form.level,
            color: form.color,
            description: form.description,
            protectionMeasures: form.protectionMeasures,
            sort: form.sort
          })
          ElMessage.success('新增成功')
        }
        dialogVisible.value = false
        await loadLevelList()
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

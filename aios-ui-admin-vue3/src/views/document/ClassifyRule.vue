<template>
  <ContentWrap>
    <!-- 搜索栏 -->
    <el-form :model="queryParams" inline>
      <el-form-item label="规则名称">
        <el-input v-model="queryParams.name" placeholder="请输入" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="规则类型">
        <el-select v-model="queryParams.type" placeholder="全部" clearable>
          <el-option label="关键词" :value="1" />
          <el-option v-if="showAdvanced" label="正则表达式" :value="2" />
          <el-option label="扩展名" :value="3" />
          <el-option label="分类继承" :value="4" />
          <el-option v-if="showAdvanced" label="数据分类" :value="5" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-switch v-model="showAdvanced" active-text="高级规则" inactive-text="" style="margin-right: 12px;" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="queryParams.enabled" placeholder="全部" clearable>
          <el-option label="启用" :value="true" />
          <el-option label="停用" :value="false" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleQuery">搜索</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-card style="margin-top: 16px;">
      <template #header>
        <div class="card-header">
          <span>分类规则管理</span>
          <el-button type="primary" @click="handleAdd" size="small">新增规则</el-button>
        </div>
      </template>

      <el-table :data="tableData" border v-loading="loading" stripe>
        <el-table-column prop="name" label="规则名称" min-width="140" show-overflow-tooltip />
        <el-table-column prop="type" label="类型" width="110" align="center">
          <template #default="{ row }">
            <el-tag size="small">{{ ruleTypeMap[row.type] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="matchCondition" label="匹配条件" min-width="160" show-overflow-tooltip />
        <el-table-column prop="suggestLevelName" label="建议等级" width="110" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.suggestLevelName" size="small">{{ row.suggestLevelName }}</el-tag>
            <span v-else>等级{{ row.suggestLevel }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="priority" label="优先级" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : 'danger'" size="small">
              {{ row.status === 0 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" align="center">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)" size="small">编辑</el-button>
            <el-button link :type="row.status === 0 ? 'warning' : 'success'" @click="handleToggle(row)" size="small">
              {{ row.status === 0 ? '停用' : '启用' }}
            </el-button>
            <el-button link type="danger" @click="handleDelete(row)" size="small">删除</el-button>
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

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="580px">
      <el-form :model="form" :rules="formRules" label-width="110px" ref="formRef">
        <el-form-item label="规则名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入规则名称" />
        </el-form-item>
        <el-form-item label="规则类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择" :disabled="!!form.id" @change="onTypeChange">
            <el-option label="关键词匹配" :value="1" />
            <el-option v-if="showAdvanced" label="正则表达式" :value="2" />
            <el-option label="扩展名匹配" :value="3" />
            <el-option label="分类继承" :value="4" />
            <el-option v-if="showAdvanced" label="数据分类" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="匹配条件" prop="matchCondition">
          <el-input
            v-model="form.matchCondition"
            type="textarea"
            :rows="2"
            :placeholder="matchConditionPlaceholder"
          />
        </el-form-item>
        <el-form-item label="建议等级" prop="suggestLevel">
          <el-select v-model="form.suggestLevel" placeholder="请选择">
            <el-option v-for="lv in levelOptions" :key="lv.level" :label="lv.name" :value="lv.level" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="form.type === 4" label="关联分类">
          <el-input-number v-model="form.categoryId" :min="1" controls-position="right" placeholder="分类ID" />
        </el-form-item>
        <el-form-item v-if="form.type === 5" label="关联数据分类">
          <el-select v-model="form.dataCategoryId" placeholder="请选择数据分类" clearable style="width: 100%">
            <el-option v-for="cat in dataCategoryOptions" :key="cat.id" :label="cat.name" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="优先级">
          <el-input-number v-model="form.priority" :min="0" controls-position="right" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="规则描述" />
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
import {
  getClassifyRulePage,
  createClassifyRule,
  updateClassifyRule,
  deleteClassifyRule,
  getClassifyLevelList,
  getDataCategoryList,
  type ClassifyRuleVO,
  type ClassifyLevelVO,
  type DataCategoryVO
} from '@/api/classify/classify'

const formRef = ref<FormInstance>()
const dialogVisible = ref(false)
const dialogTitle = ref('新增规则')
const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref<ClassifyRuleVO[]>([])
const total = ref(0)
const levelOptions = ref<ClassifyLevelVO[]>([])
const dataCategoryOptions = ref<DataCategoryVO[]>([])
const showAdvanced = ref(false)  // 高级规则开关（正则表达式、数据分类）

const ruleTypeMap: Record<number, string> = { 1: '关键词', 2: '正则表达式', 3: '扩展名', 4: '分类继承', 5: '数据分类' }

const queryParams = reactive({
  name: '',
  type: undefined as number | undefined,
  enabled: undefined as boolean | undefined,
  pageNo: 1,
  pageSize: 10
})

const form = reactive({
  id: undefined as number | undefined,
  name: '',
  type: 1,
  matchCondition: '',
  suggestLevel: 3,
  categoryId: undefined as number | undefined,
  dataCategoryId: undefined as number | undefined,
  priority: 0,
  enabled: true,
  description: ''
})

const matchConditionPlaceholder = computed(() => {
  switch (form.type) {
    case 1: return '多个关键词用逗号分隔，如：机密,绝密,秘密'
    case 2: return '输入正则表达式，如：\\d{17}[0-9Xx]'
    case 3: return '多个扩展名用逗号分隔，如：pdf,doc,docx'
    case 4: return '输入匹配条件'
    case 5: return '选择数据分类后自动匹配'
    default: return '请输入匹配条件'
  }
})

const formRules: FormRules = {
  name: [{ required: true, message: '请输入规则名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择规则类型', trigger: 'change' }],
  matchCondition: [{ required: true, message: '请输入匹配条件', trigger: 'blur' }],
  suggestLevel: [{ required: true, message: '请选择建议等级', trigger: 'change' }]
}

const onTypeChange = () => {
  form.matchCondition = ''
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getClassifyRulePage(queryParams)
    tableData.value = res.list || []
    total.value = res.total || 0
  } catch (e) {
    console.error('加载规则失败', e)
  } finally {
    loading.value = false
  }
}

const loadLevelOptions = async () => {
  try {
    const data = await getClassifyLevelList()
    levelOptions.value = data || []
  } catch (e) {
    console.error('加载分级标准失败', e)
  }
}

const loadDataCategoryOptions = async () => {
  try {
    dataCategoryOptions.value = await getDataCategoryList() || []
  } catch (e) {
    console.error('加载数据分类失败', e)
  }
}

const handleQuery = () => {
  queryParams.pageNo = 1
  loadData()
}

const resetQuery = () => {
  queryParams.name = ''
  queryParams.type = undefined
  queryParams.enabled = undefined
  queryParams.pageNo = 1
  loadData()
}

const handleAdd = () => {
  dialogTitle.value = '新增规则'
  form.id = undefined
  form.name = ''
  form.type = 1
  form.matchCondition = ''
  form.suggestLevel = 3
  form.categoryId = undefined
  form.dataCategoryId = undefined
  form.priority = 0
  form.enabled = true
  form.description = ''
  dialogVisible.value = true
}

const handleEdit = (row: ClassifyRuleVO) => {
  dialogTitle.value = '编辑规则'
  form.id = row.id
  form.name = row.name
  form.type = row.type
  form.matchCondition = row.matchCondition
  form.suggestLevel = row.suggestLevel
  form.categoryId = row.categoryId
  form.dataCategoryId = row.dataCategoryId
  form.priority = row.priority
  form.enabled = row.status === 0
  form.description = row.description || ''
  dialogVisible.value = true
}

const handleToggle = async (row: ClassifyRuleVO) => {
  try {
    await updateClassifyRule({ id: row.id, enabled: row.status !== 0 })
    ElMessage.success(row.status === 0 ? '已停用' : '已启用')
    await loadData()
  } catch {
    ElMessage.error('操作失败')
  }
}

const handleDelete = async (row: ClassifyRuleVO) => {
  try {
    await ElMessageBox.confirm(`确定要删除规则"${row.name}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteClassifyRule(row.id)
    ElMessage.success('删除成功')
    await loadData()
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
          await updateClassifyRule({
            id: form.id,
            name: form.name,
            matchCondition: form.matchCondition,
            suggestLevel: form.suggestLevel,
            categoryId: form.categoryId,
            dataCategoryId: form.dataCategoryId,
            priority: form.priority,
            enabled: form.enabled,
            description: form.description
          })
          ElMessage.success('更新成功')
        } else {
          await createClassifyRule({
            name: form.name,
            type: form.type,
            matchCondition: form.matchCondition,
            suggestLevel: form.suggestLevel,
            categoryId: form.categoryId,
            dataCategoryId: form.dataCategoryId,
            priority: form.priority,
            enabled: form.enabled,
            description: form.description
          })
          ElMessage.success('新增成功')
        }
        dialogVisible.value = false
        await loadData()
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
  loadData()
  loadLevelOptions()
  loadDataCategoryOptions()
})
</script>

<style scoped lang="scss">
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>

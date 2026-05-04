<template>
  <ContentWrap>
    <el-card class="upload-card">
      <template #header>
        <div class="card-header">
          <span>文档上传</span>
        </div>
      </template>

      <!-- 拖拽上传区域 -->
      <el-upload
        ref="uploadRef"
        class="upload-demo"
        drag
        :action="uploadUrl"
        :headers="uploadHeaders"
        :on-success="handleUploadSuccess"
        :on-error="handleUploadError"
        :on-progress="handleUploadProgress"
        :before-upload="beforeUpload"
        :on-change="handleFileChange"
        :auto-upload="false"
        :limit="10"
        :on-exceed="handleExceed"
        multiple
      >
        <el-icon class="el-icon--upload"><upload-filled /></el-icon>
        <div class="el-upload__text">
          拖拽文件到此处或 <em>点击上传</em>
        </div>
        <template #tip>
          <div class="el-upload__tip">
            支持扩展名：.pdf .doc .docx .txt .md，单个文件不超过 50MB
          </div>
        </template>
      </el-upload>

      <!-- 文档信息表单 -->
      <el-form
        v-if="selectedFile"
        ref="formRef"
        :model="documentForm"
        :rules="formRules"
        label-width="100px"
        class="document-form"
      >
        <el-form-item label="文档标题" prop="title">
          <el-input v-model="documentForm.title" placeholder="请输入文档标题" />
        </el-form-item>

        <el-form-item label="所属分类" prop="categoryId">
          <el-tree-select
            v-model="documentForm.categoryId"
            :data="categoryTreeData"
            :props="{ label: 'name', value: 'id', children: 'children' }"
            placeholder="请选择分类"
            clearable
            check-strictly
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="标签" prop="tagIds">
          <el-select
            v-model="documentForm.tagIds"
            multiple
            placeholder="请选择标签"
            style="width: 100%"
          >
            <el-option
              v-for="tag in tagList"
              :key="tag.id"
              :label="tag.name"
              :value="tag.id"
            >
              <span style="display: flex; align-items: center; gap: 6px;">
                <span
                  style="width: 12px; height: 12px; border-radius: 2px; display: inline-block;"
                  :style="{ backgroundColor: tag.color }"
                ></span>
                {{ tag.name }}
              </span>
            </el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="密级" prop="secretLevel">
          <el-select v-model="documentForm.secretLevel" placeholder="请选择密级" style="width: 100%">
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
        </el-form-item>

        <el-form-item label="数据分类" prop="dataCategoryId">
          <el-select v-model="documentForm.dataCategoryId" placeholder="请选择数据分类（合规维度）" clearable style="width: 100%">
            <el-option
              v-for="cat in dataCategoryList"
              :key="cat.id"
              :label="cat.name"
              :value="cat.id"
            />
          </el-select>
          <div style="font-size: 12px; color: #999; margin-top: 4px;">按 GB/T 43697 标准分类，用于数据安全合规管理</div>
        </el-form-item>

        <el-form-item label="摘要" prop="summary">
          <el-input
            v-model="documentForm.summary"
            type="textarea"
            :rows="3"
            placeholder="请输入文档摘要"
          />
        </el-form-item>

        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="documentForm.status">
            <el-radio :label="0">草稿</el-radio>
            <el-radio :label="1">已发布</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="uploading">
            {{ uploading ? '上传中...' : '提交上传' }}
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 上传进度 -->
      <el-progress
        v-if="uploadProgress > 0 && uploading"
        :percentage="uploadProgress"
        :status="uploadStatus"
      />
    </el-card>
  </ContentWrap>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, type FormInstance, type FormRules, type UploadProps } from 'element-plus'
import { UploadFilled } from '@element-plus/icons-vue'
import {
  createDocument,
  uploadDocumentFile,
  getCategoryTree,
  getTagList
} from '@/api/document/document'
import type { DocumentCategoryVO, DocumentTagVO } from '@/api/document/document'
import { getClassifyLevelList, getDataCategoryList, type ClassifyLevelVO, type DataCategoryVO } from '@/api/classify/classify'
import { getAccessToken } from '@/utils/auth'

const uploadRef = ref()
const formRef = ref<FormInstance>()

const selectedFile = ref<File | null>(null)
const uploading = ref(false)
const uploadProgress = ref(0)
const uploadStatus = ref<'success' | 'exception' | 'warning' | ''>('')

const categoryTreeData = ref<DocumentCategoryVO[]>([])
const tagList = ref<DocumentTagVO[]>([])
const levelList = ref<ClassifyLevelVO[]>([])
const dataCategoryList = ref<DataCategoryVO[]>([])

const documentForm = reactive({
  title: '',
  summary: '',
  status: 0,
  categoryId: undefined as number | undefined,
  tagIds: [] as number[],
  secretLevel: 1 as number,
  dataCategoryId: undefined as number | undefined,
  filePath: '',
  fileName: '',
  fileSize: 0,
  fileType: ''
})

const formRules: FormRules = {
  title: [{ required: true, message: '请输入文档标题', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

// 加载分类树
const loadCategoryTree = async () => {
  try {
    categoryTreeData.value = await getCategoryTree() || []
  } catch (e) {
    console.error('加载分类树失败', e)
  }
}

// 加载标签列表
const loadTagList = async () => {
  try {
    tagList.value = await getTagList({ status: 0 }) || []
  } catch (e) {
    console.error('加载标签列表失败', e)
  }
}

// 加载分级标准列表
const loadLevelList = async () => {
  try {
    levelList.value = await getClassifyLevelList() || []
  } catch (e) {
    console.error('加载分级标准失败', e)
  }
}

// 加载数据分类列表
const loadDataCategoryList = async () => {
  try {
    dataCategoryList.value = await getDataCategoryList() || []
  } catch (e) {
    console.error('加载数据分类失败', e)
  }
}

// 上传URL
const uploadUrl =
  (import.meta.env.VITE_BASE_URL || '') +
  (import.meta.env.VITE_API_URL || '/admin-api') +
  '/document/document/upload'

// 上传请求头
const uploadHeaders = computed(() => ({
  Authorization: 'Bearer ' + getAccessToken()
}))

// 文件选择变化
const handleFileChange: UploadProps['onChange'] = (uploadFile) => {
  if (uploadFile.raw) {
    selectedFile.value = uploadFile.raw
    documentForm.title = uploadFile.name.split('.')[0]
    documentForm.fileName = uploadFile.name
    documentForm.fileSize = uploadFile.size || 0
    documentForm.fileType = uploadFile.name.split('.').pop() || ''
  }
}

// 上传前校验
const beforeUpload: UploadProps['beforeUpload'] = (rawFile) => {
  const isLt50M = rawFile.size / 1024 / 1024 < 50
  if (!isLt50M) {
    ElMessage.error('上传文件大小不能超过 50MB!')
    return false
  }
  return true
}

// 文件超出限制
const handleExceed: UploadProps['onExceed'] = () => {
  ElMessage.warning('最多只能上传 10 个文件!')
}

// 上传进度
const handleUploadProgress = (event: any) => {
  uploadProgress.value = Math.round((event.loaded / event.total) * 100)
}

// 上传成功
const handleUploadSuccess = async (response: any) => {
  uploadProgress.value = 100
  uploadStatus.value = 'success'
  ElMessage.success('文件上传成功!')
  handleReset()
}

// 上传失败
const handleUploadError = () => {
  uploadStatus.value = 'exception'
  ElMessage.error('文件上传失败!')
}

// 提交上传
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return false

    if (!selectedFile.value) {
      ElMessage.warning('请选择要上传的文件!')
      return false
    }

    uploading.value = true
    uploadProgress.value = 0
    uploadStatus.value = ''

    try {
      // 第1步：上传文件到存储
      const formData = new FormData()
      formData.append('file', selectedFile.value)
      const filePath = await uploadDocumentFile(formData)

      // 第2步：创建文档记录（写入数据库）
      await createDocument({
        title: documentForm.title,
        summary: documentForm.summary,
        status: documentForm.status,
        categoryId: documentForm.categoryId,
        secretLevel: documentForm.secretLevel,
        dataCategoryId: documentForm.dataCategoryId,
        tagIds: documentForm.tagIds,
        filePath: filePath,
        fileName: documentForm.fileName,
        fileSize: documentForm.fileSize,
        fileType: documentForm.fileType
      })

      ElMessage.success('文档上传成功!')
      handleReset()
    } catch (error) {
      console.error('上传失败:', error)
      ElMessage.error('文档上传失败!')
    } finally {
      uploading.value = false
    }
  })
}

// 重置
const handleReset = () => {
  formRef.value?.resetFields()
  selectedFile.value = null
  uploadProgress.value = 0
  uploadStatus.value = ''
  documentForm.title = ''
  documentForm.summary = ''
  documentForm.categoryId = undefined
  documentForm.tagIds = []
  documentForm.secretLevel = 1
  documentForm.dataCategoryId = undefined
  documentForm.filePath = ''
  documentForm.fileName = ''
  documentForm.fileSize = 0
  documentForm.fileType = ''
  uploadRef.value?.clearFiles()
}

onMounted(() => {
  loadCategoryTree()
  loadTagList()
  loadLevelList()
  loadDataCategoryList()
})
</script>

<style scoped lang="scss">
.upload-card {
  max-width: 800px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.upload-demo {
  margin-bottom: 30px;
}

.el-icon--upload {
  font-size: 67px;
  color: var(--el-text-color-placeholder);
  margin-bottom: 16px;
}

.el-upload__text {
  font-size: 14px;
  color: var(--el-text-color-regular);
}

.el-upload__tip {
  margin-top: 7px;
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.document-form {
  margin-top: 30px;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 4px;
}

.el-progress {
  margin-top: 20px;
}
</style>

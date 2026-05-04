<template>
  <div class="document-test-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>文档管理诊断页面</span>
        </div>
      </template>

      <div class="page-content">
        <h2>系统状态检查</h2>

        <el-row :gutter="20">
          <el-col :span="12">
            <div class="status-item">
              <h3>登录状态</h3>
              <p v-if="isLoggedIn" class="status success">✅ 已登录</p>
              <p v-else class="status error">❌ 未登录</p>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="status-item">
              <h3>Token状态</h3>
              <p v-if="token" class="status success">✅ Token存在</p>
              <p v-else class="status error">❌ Token不存在</p>
            </div>
          </el-col>
        </el-row>

        <div class="test-section">
          <h3>API测试</h3>
          <el-button type="primary" @click="testDocumentAPI" :loading="loading">
            测试文档列表API
          </el-button>
          <el-button @click="clearError">清除错误</el-button>

          <div v-if="apiResult" class="result-box">
            <h4>API返回结果：</h4>
            <pre>{{ JSON.stringify(apiResult, null, 2) }}</pre>
          </div>

          <div v-if="error" class="error-box">
            <h4>错误信息：</h4>
            <p>{{ error }}</p>
          </div>
        </div>

        <div class="info-box">
          <h3>诊断信息</h3>
          <ul>
            <li>当前时间：{{ currentTime }}</li>
            <li>后端地址：http://localhost:48080</li>
            <li>前端地址：http://localhost:84</li>
            <li>API路径：/admin-api/document/document/page</li>
          </ul>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getDocumentPage } from '@/api/document/document'
import { getAccessToken } from '@/utils/auth'

const isLoggedIn = ref(false)
const token = ref('')
const loading = ref(false)
const apiResult = ref<any>(null)
const error = ref<string>('')
const currentTime = ref('')

// 检查登录状态
const checkLoginStatus = () => {
  token.value = getAccessToken() || ''
  isLoggedIn.value = !!token.value
  console.log('登录状态:', isLoggedIn.value)
  console.log('Token:', token.value ? '存在' : '不存在')
}

// 测试文档API
const testDocumentAPI = async () => {
  loading.value = true
  error.value = ''
  apiResult.value = null

  try {
    console.log('开始测试文档API...')
    console.log('Token:', token.value)

    const result = await getDocumentPage({
      pageNo:1,
      pageSize: 10
    })

    console.log('API测试成功:', result)
    apiResult.value = result
    ElMessage.success('API测试成功！')
  } catch (err: any) {
    console.error('API测试失败:', err)
    error.value = err.message || JSON.stringify(err)
    ElMessage.error('API测试失败！')
  } finally {
    loading.value = false
  }
}

// 清除错误
const clearError = () => {
  error.value = ''
  apiResult.value = null
}

// 更新时间
const updateTime = () => {
  currentTime.value = new Date().toLocaleString('zh-CN')
}

onMounted(() => {
  console.log('文档诊断页面已加载')
  checkLoginStatus()
  updateTime()
  setInterval(updateTime, 1000)
})
</script>

<style scoped>
.document-test-page {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.page-content {
  padding: 20px 0;
}

h2, h3, h4 {
  margin-bottom: 15px;
  color: var(--el-text-color-primary);
}

.status-item {
  padding: 15px;
  background: #f5f7fa;
  border-radius: 4px;
  margin-bottom: 20px;
}

.status.success {
  color: #67c23a;
  font-weight: bold;
}

.status.error {
  color: #f56c6c;
  font-weight: bold;
}

.test-section {
  margin: 30px 0;
  padding: 20px;
  background: #ecf5ff;
  border-radius: 4px;
}

.result-box {
  margin-top: 20px;
  padding: 15px;
  background: #f0f9ff;
  border: 1px solid #b3d8ff;
  border-radius: 4px;
}

.result-box pre {
  white-space: pre-wrap;
  word-wrap: break-word;
  font-size: 12px;
}

.error-box {
  margin-top: 20px;
  padding: 15px;
  background: #fef0f0;
  border: 1px solid #fbc4c4;
  border-radius: 4px;
  color: #f56c6c;
}

.info-box {
  margin-top: 30px;
  padding: 20px;
  background: #f4f4f5;
  border-radius: 4px;
}

.info-box ul {
  margin: 10px 0;
  padding-left: 20px;
}

.info-box li {
  margin: 8px 0;
  color: var(--el-text-color-regular);
}
</style>

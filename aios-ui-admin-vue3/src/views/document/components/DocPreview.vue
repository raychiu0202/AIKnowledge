<template>
  <div class="doc-preview">
    <!-- 加载中 -->
    <div v-if="loading" class="preview-loading">
      <el-icon class="is-loading" :size="32"><Loading /></el-icon>
      <span>加载中...</span>
    </div>

    <!-- 加载失败 -->
    <div v-else-if="loadError" class="preview-loading">
      <el-icon :size="32" color="#F56C6C"><CircleCloseFilled /></el-icon>
      <span>{{ loadError }}</span>
    </div>

    <!-- 文本类 -->
    <div v-else-if="previewType === 'text'" class="preview-text">
      <pre class="text-content">{{ textContent }}</pre>
    </div>

    <!-- PDF -->
    <div v-else-if="previewType === 'pdf'" class="preview-pdf">
      <iframe :src="blobUrl" class="pdf-frame" frameborder="0"></iframe>
    </div>

    <!-- 图片 -->
    <div v-else-if="previewType === 'image'" class="preview-image">
      <el-image
        :src="blobUrl"
        fit="contain"
        :preview-src-list="[blobUrl]"
        class="preview-img"
      />
    </div>

    <!-- 音频 -->
    <div v-else-if="previewType === 'audio'" class="preview-media">
      <div class="media-icon">
        <Icon icon="ep:headset" :size="64" color="#409EFF" />
      </div>
      <p class="media-label">{{ fileName }}</p>
      <audio controls :src="blobUrl" class="audio-player"></audio>
    </div>

    <!-- 视频 -->
    <div v-else-if="previewType === 'video'" class="preview-media">
      <video controls :src="blobUrl" class="video-player"></video>
    </div>

    <!-- 不支持预览 -->
    <div v-else class="preview-unsupported">
      <Icon icon="ep:document" :size="48" color="#C0C4CC" />
      <p class="unsupported-text">该文件格式（{{ fileType }}）暂不支持在线预览</p>
      <el-button type="primary" @click="$emit('download')">
        <el-icon><Download /></el-icon>
        下载文件
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onBeforeUnmount, watch } from 'vue'
import { Loading, Download, CircleCloseFilled } from '@element-plus/icons-vue'
import { getAccessToken } from '@/utils/auth'

const props = defineProps<{
  documentId: number
  fileName: string
  fileType: string
}>()

defineEmits(['download'])

const loading = ref(false)
const loadError = ref('')
const textContent = ref('')
const blobUrl = ref('')

const baseUrl = (import.meta.env.VITE_BASE_URL || 'http://localhost:48080') +
  (import.meta.env.VITE_API_URL || '/admin-api')

const previewUrl = computed(() => {
  return `${baseUrl}/document/document/download-file?id=${props.documentId}&t=${Date.now()}`
})

// 文件类型 → MIME 映射
const mimeMap: Record<string, string> = {
  pdf: 'application/pdf',
  jpg: 'image/jpeg', jpeg: 'image/jpeg', png: 'image/png', gif: 'image/gif',
  bmp: 'image/bmp', webp: 'image/webp', svg: 'image/svg+xml', ico: 'image/x-icon',
  tiff: 'image/tiff', tif: 'image/tiff',
  mp3: 'audio/mpeg', wav: 'audio/wav', ogg: 'audio/ogg', flac: 'audio/flac',
  aac: 'audio/aac', wma: 'audio/x-ms-wma', m4a: 'audio/mp4',
  mp4: 'video/mp4', webm: 'video/webm', mkv: 'video/x-matroska',
  avi: 'video/x-msvideo', mov: 'video/quicktime', wmv: 'video/x-ms-wmv',
  flv: 'video/x-flv', m4v: 'video/mp4'
}

// 文件类型分类
const previewType = computed(() => {
  const ext = (props.fileType || '').toLowerCase()
  if (['txt', 'md', 'csv', 'json', 'log', 'xml', 'html', 'htm', 'yaml', 'yml', 'ini', 'conf', 'cfg', 'sh', 'bat', 'py', 'java', 'js', 'ts', 'css', 'sql'].includes(ext)) {
    return 'text'
  }
  if (ext === 'pdf') return 'pdf'
  if (['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp', 'svg', 'ico', 'tiff', 'tif'].includes(ext)) {
    return 'image'
  }
  if (['mp3', 'wav', 'ogg', 'flac', 'aac', 'wma', 'm4a'].includes(ext)) {
    return 'audio'
  }
  if (['mp4', 'webm', 'mkv', 'avi', 'mov', 'wmv', 'flv', 'm4v'].includes(ext)) {
    return 'video'
  }
  return 'unsupported'
})

// 释放旧的 blob URL
const revokeOldUrl = () => {
  if (blobUrl.value) {
    URL.revokeObjectURL(blobUrl.value)
    blobUrl.value = ''
  }
}

// 通过 fetch（带认证）加载文件内容
const loadFile = async () => {
  const type = previewType.value
  if (type === 'unsupported') return

  loading.value = true
  loadError.value = ''
  revokeOldUrl()

  try {
    const token = getAccessToken()
    const res = await fetch(previewUrl.value, {
      headers: { 'Authorization': `Bearer ${token}`, 'tenant-id': '1' }
    })

    if (!res.ok) {
      loadError.value = `加载失败（${res.status}）`
      return
    }

    if (type === 'text') {
      textContent.value = await res.text()
    } else {
      const blob = await res.blob()
      // 优先使用后端返回的 Content-Type，否则用本地 MIME 映射
      const contentType = res.headers.get('Content-Type') || mimeMap[(props.fileType || '').toLowerCase()] || blob.type || 'application/octet-stream'
      const typedBlob = new Blob([blob], { type: contentType })
      blobUrl.value = URL.createObjectURL(typedBlob)
    }
  } catch {
    loadError.value = '加载失败'
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadFile()
})

watch(() => props.documentId, () => {
  loadFile()
})

onBeforeUnmount(() => {
  revokeOldUrl()
})
</script>

<style scoped lang="scss">
.doc-preview {
  min-height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.preview-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  color: #909399;
  padding: 40px;
}

.preview-text {
  width: 100%;
  max-height: 70vh;
  overflow: auto;

  .text-content {
    background: #f8f9fa;
    border: 1px solid #e4e7ed;
    border-radius: 4px;
    padding: 16px;
    font-size: 13px;
    line-height: 1.6;
    white-space: pre-wrap;
    word-wrap: break-word;
    margin: 0;
    font-family: 'Menlo', 'Monaco', 'Courier New', monospace;
  }
}

.preview-pdf {
  width: 100%;

  .pdf-frame {
    width: 100%;
    height: 70vh;
    border: 1px solid #e4e7ed;
    border-radius: 4px;
  }
}

.preview-image {
  width: 100%;
  display: flex;
  justify-content: center;
  padding: 16px;

  .preview-img {
    max-height: 70vh;
    max-width: 100%;
  }
}

.preview-media {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  padding: 24px;

  .media-icon {
    padding: 20px;
    background: #ecf5ff;
    border-radius: 50%;
  }

  .media-label {
    font-size: 14px;
    color: #606266;
    margin: 0;
  }

  .audio-player {
    width: 100%;
    max-width: 500px;
  }

  .video-player {
    width: 100%;
    max-width: 100%;
    max-height: 60vh;
    border-radius: 4px;
  }
}

.preview-unsupported {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 40px;

  .unsupported-text {
    color: #909399;
    font-size: 14px;
    margin: 0;
  }
}
</style>

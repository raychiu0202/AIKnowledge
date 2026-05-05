<template>
  <ContentWrap>
    <!-- 搜索表单 -->
    <el-form :model="queryParams" :inline="true" class="search-form">
      <el-form-item label="关键词">
        <el-input
          v-model="queryParams.title"
          placeholder="搜索文档标题/摘要"
          clearable
          style="width: 240px"
          @input="handleSearchInput"
          @keyup.enter="handleSearchSubmit"
          @focus="showSearchHistory = true"
          @blur="handleSearchBlur"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <!-- 搜索历史下拉 -->
        <div v-if="showSearchHistory && searchHistory.length > 0" class="search-history-dropdown">
          <div class="search-history-header">
            <span>搜索历史</span>
            <el-button link type="info" size="small" @click="clearSearchHistory">清空</el-button>
          </div>
          <div
            v-for="(item, index) in searchHistory"
            :key="index"
            class="search-history-item"
            @mousedown.prevent="applySearchHistory(item)"
          >
            {{ item }}
          </div>
        </div>
      </el-form-item>
      <el-form-item label="所属分类">
        <el-tree-select
          v-model="queryParams.categoryId"
          :data="categoryTreeData"
          :props="{ label: 'name', value: 'id', children: 'children' }"
          placeholder="请选择分类"
          clearable
          check-strictly
          style="width: 200px"
        />
      </el-form-item>
      <el-form-item label="标签">
        <el-select
          v-model="queryParams.tagId"
          placeholder="请选择标签"
          clearable
          style="width: 200px"
        >
          <el-option
            v-for="tag in allTagList"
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
      <el-form-item label="状态">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
          <el-option label="全部" value="" />
          <el-option label="草稿" :value="0" />
          <el-option label="已发布" :value="1" />
          <el-option label="已归档" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="密级">
        <el-select v-model="queryParams.secretLevel" placeholder="请选择密级" clearable>
          <el-option v-for="lv in levelList" :key="lv.level" :label="lv.name" :value="lv.level">
            <span style="display: flex; align-items: center; gap: 6px;">
              <span style="width: 12px; height: 12px; border-radius: 2px; display: inline-block;" :style="{ backgroundColor: lv.color }"></span>
              {{ lv.name }}
            </span>
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="数据分类">
        <el-select v-model="queryParams.dataCategoryId" placeholder="请选择" clearable>
          <el-option v-for="cat in dataCategoryList" :key="cat.id" :label="cat.name" :value="cat.id" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleQuery">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 操作按钮 -->
    <div class="mb-4" style="display: flex; align-items: center; gap: 8px; flex-wrap: wrap;">
      <el-button type="primary" @click="handleUpload">
        <el-icon><Upload /></el-icon>
        上传文档
      </el-button>
      <template v-if="selectedRows.length > 0">
        <el-tag type="info" size="large">已选 {{ selectedRows.length }} 项</el-tag>
        <el-button type="warning" @click="showBatchSecretLevel">批量修改密级</el-button>
        <el-button type="warning" @click="showBatchCategory">批量修改分类</el-button>
        <el-button type="danger" @click="handleBatchDelete">批量删除</el-button>
      </template>
    </div>

    <!-- 文档表格 -->
    <el-table v-loading="loading" :data="documentList" border style="width: 100%" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="45" />
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="title" label="文档标题" min-width="180" />
      <el-table-column prop="categoryName" label="分类" width="120">
        <template #default="{ row }">
          <span v-if="row.categoryName">{{ row.categoryName }}</span>
          <span v-else style="color: #999">未分类</span>
        </template>
      </el-table-column>
      <el-table-column label="标签" width="200">
        <template #default="{ row }">
          <template v-if="row.tags && row.tags.length > 0">
            <el-tag
              v-for="tag in row.tags"
              :key="tag.id"
              size="small"
              :color="tag.color"
              effect="dark"
              style="border: none; margin-right: 4px;"
            >
              {{ tag.name }}
            </el-tag>
          </template>
          <span v-else style="color: #999">无标签</span>
        </template>
      </el-table-column>
      <el-table-column prop="fileName" label="文件名" min-width="150">
        <template #default="{ row }">
          <Icon :icon="getFileIcon(row.fileType)" class="mr-4px" :style="{ color: getFileColor(row.fileType) }" />
          {{ row.fileName }}
        </template>
      </el-table-column>
      <el-table-column label="密级" width="90" align="center">
        <template #default="{ row }">
          <el-tag v-if="row.secretLevelName" size="small" :color="getLevelColor(row.secretLevel)" effect="dark" style="border: none;">
            {{ row.secretLevelName }}
          </el-tag>
          <span v-else style="color: #999">未分级</span>
        </template>
      </el-table-column>
      <el-table-column label="数据分类" width="110" align="center">
        <template #default="{ row }">
          <span v-if="row.dataCategoryName">{{ row.dataCategoryName }}</span>
          <span v-else style="color: #999">未分类</span>
        </template>
      </el-table-column>
      <el-table-column prop="fileSize" label="文件大小" width="100">
        <template #default="{ row }">
          {{ formatFileSize(row.fileSize) }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="80">
        <template #default="{ row }">
          <el-tag v-if="row.status === 0" type="info" size="small">草稿</el-tag>
          <el-tag v-else-if="row.status === 1" type="success" size="small">已发布</el-tag>
          <el-tag v-else-if="row.status === 2" type="warning" size="small">已归档</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="170" />
      <el-table-column label="操作" width="280" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handlePreview(row)">预览</el-button>
          <el-button link type="primary" @click="handleView(row.id)">查看</el-button>
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="primary" @click="handleDownload(row.id)">下载</el-button>
          <el-button link type="danger" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="queryParams.pageNo"
        v-model:page-size="queryParams.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleQuery"
        @current-change="handleQuery"
      />
    </div>

    <!-- 文档详情对话框（Tab 形式） -->
    <el-dialog v-model="detailDialogVisible" :title="currentDocument?.title || '文档详情'" width="750px" top="5vh" destroy-on-close>
      <el-tabs v-model="detailActiveTab" @tab-change="handleDetailTabChange">
        <!-- Tab 1: 基本信息 -->
        <el-tab-pane label="基本信息" name="info">
          <el-descriptions v-if="currentDocument" :column="2" border>
            <el-descriptions-item label="文档ID">{{ currentDocument.id }}</el-descriptions-item>
            <el-descriptions-item label="文档标题">{{ currentDocument.title }}</el-descriptions-item>
            <el-descriptions-item label="分类">{{ currentDocument.categoryName || '未分类' }}</el-descriptions-item>
            <el-descriptions-item label="标签">
              <template v-if="currentDocument.tags && currentDocument.tags.length > 0">
                <el-tag v-for="tag in currentDocument.tags" :key="tag.id" size="small" :color="tag.color" effect="dark" style="border: none; margin-right: 4px;">{{ tag.name }}</el-tag>
              </template>
              <span v-else>无标签</span>
            </el-descriptions-item>
            <el-descriptions-item label="文件名">{{ currentDocument.fileName }}</el-descriptions-item>
            <el-descriptions-item label="文件大小">{{ formatFileSize(currentDocument.fileSize) }}</el-descriptions-item>
            <el-descriptions-item label="密级">
              <el-tag v-if="currentDocument.secretLevelName" size="small" :color="getLevelColor(currentDocument.secretLevel)" effect="dark" style="border: none;">{{ currentDocument.secretLevelName }}</el-tag>
              <span v-else>未分级</span>
            </el-descriptions-item>
            <el-descriptions-item label="数据分类">{{ currentDocument.dataCategoryName || '未分类' }}</el-descriptions-item>
            <el-descriptions-item label="版本">{{ currentDocument.version }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag v-if="currentDocument.status === 0" type="info" size="small">草稿</el-tag>
              <el-tag v-else-if="currentDocument.status === 1" type="success" size="small">已发布</el-tag>
              <el-tag v-else type="warning" size="small">已归档</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="摘要" :span="2">{{ currentDocument.summary || '无' }}</el-descriptions-item>
            <el-descriptions-item label="浏览次数">{{ currentDocument.viewCount }}</el-descriptions-item>
            <el-descriptions-item label="下载次数">{{ currentDocument.downloadCount }}</el-descriptions-item>
            <el-descriptions-item label="创建时间" :span="2">{{ currentDocument.createTime }}</el-descriptions-item>
          </el-descriptions>
        </el-tab-pane>

        <!-- Tab 2: 分段管理 -->
        <el-tab-pane label="分段管理" name="segments">
          <!-- 向量化状态 -->
          <el-alert
            v-if="vectorStatus.status === 'none'"
            title="该文档尚未向量化"
            description="文档发布后将自动进行分段和向量化处理"
            type="info"
            :closable="false"
            show-icon
            style="margin-bottom: 16px;"
          />
          <el-alert
            v-else-if="vectorStatus.status === 'completed'"
            :title="`向量化完成（${vectorStatus.totalSegments} 个分段，共 ${vectorStatus.totalTokens} Token）`"
            type="success"
            :closable="false"
            show-icon
            style="margin-bottom: 16px;"
          />
          <el-alert
            v-else-if="vectorStatus.status === 'processing'"
            title="正在处理中..."
            description="文档正在分段和向量化，请稍后刷新"
            type="warning"
            :closable="false"
            show-icon
            style="margin-bottom: 16px;"
          />

          <!-- 分段列表 -->
          <el-table v-if="segmentList.length > 0" :data="segmentList" border size="small" max-height="400">
            <el-table-column label="ID" prop="id" width="60" />
            <el-table-column label="内容预览" min-width="300">
              <template #default="{ row }">
                <span>{{ row.content?.substring(0, 150) }}{{ row.content?.length > 150 ? '...' : '' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="Token数" prop="tokens" width="80" />
            <el-table-column label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="row.status === 0 ? 'success' : 'info'" size="small">{{ row.statusName }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="140">
              <template #default="{ row }">
                <el-button link type="primary" size="small" @click="handleEditSegment(row)">编辑</el-button>
                <el-button
                  link
                  :type="row.status === 0 ? 'warning' : 'success'"
                  size="small"
                  @click="handleToggleSegment(row)"
                >
                  {{ row.status === 0 ? '禁用' : '启用' }}
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-else-if="vectorStatus.status !== 'none'" description="暂无分段数据" />
        </el-tab-pane>

        <!-- Tab 3: 相关文档 -->
        <el-tab-pane label="相关文档" name="related">
          <div v-if="relatedDocsLoading" style="text-align: center; padding: 40px;">
            <el-icon class="is-loading" :size="24"><Loading /></el-icon>
            <p style="color: #909399; margin-top: 8px;">正在分析文档关联...</p>
          </div>
          <div v-else-if="relatedDocs.length === 0" style="text-align: center; padding: 40px; color: #909399;">
            <el-empty description="暂无相关文档数据" :image-size="60" />
          </div>
          <el-table v-else :data="relatedDocs" border size="small">
            <el-table-column prop="title" label="文档标题" min-width="200" show-overflow-tooltip />
            <el-table-column prop="relationLabel" label="关联类型" width="120">
              <template #default="{ row }">
                <el-tag size="small" type="info">{{ row.relationLabel }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="relevanceScore" label="相关度" width="100">
              <template #default="{ row }">
                <el-progress :percentage="Math.round(row.relevanceScore * 100)" :stroke-width="8" :show-text="true"
                  :color="row.relevanceScore > 0.5 ? '#67C23A' : row.relevanceScore > 0.3 ? '#E6A23C' : '#909399'" />
              </template>
            </el-table-column>
            <el-table-column prop="categoryName" label="分类" width="120" />
            <el-table-column prop="description" label="描述" min-width="160" show-overflow-tooltip />
            <el-table-column label="操作" width="80">
              <template #default="{ row }">
                <el-button link type="primary" size="small" @click="handleView(row.docId)">查看</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
      <template #footer>
        <el-button @click="handleDownload(currentDocument?.id)">下载文件</el-button>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 编辑分段弹窗 -->
    <el-dialog v-model="segmentEditVisible" title="编辑分段" width="600px" destroy-on-close>
      <el-input
        v-model="segmentEditContent"
        type="textarea"
        :rows="10"
        placeholder="分段内容"
      />
      <template #footer>
        <el-button @click="segmentEditVisible = false">取消</el-button>
        <el-button type="primary" @click="submitSegmentEdit" :loading="segmentEditSubmitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- 快速预览对话框 -->
    <el-dialog v-model="previewDialogVisible" :title="previewDoc ? `${previewDoc.title} - 预览` : '文件预览'" width="85%" top="5vh" destroy-on-close>
      <DocPreview
        v-if="previewDoc"
        :document-id="previewDoc.id"
        :file-name="previewDoc.fileName || ''"
        :file-type="previewDoc.fileType || ''"
        @download="handleDownload(previewDoc.id)"
      />
      <template #footer>
        <el-button @click="handleDownload(previewDoc?.id)">下载文件</el-button>
        <el-button @click="previewDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 编辑文档对话框 -->
    <el-dialog v-model="editDialogVisible" title="编辑文档" width="600px" destroy-on-close>
      <el-form ref="editFormRef" :model="editForm" :rules="editFormRules" label-width="100px">
        <el-form-item label="文档标题" prop="title">
          <el-input v-model="editForm.title" placeholder="请输入文档标题" />
        </el-form-item>
        <el-form-item label="所属分类" prop="categoryId">
          <el-tree-select
            v-model="editForm.categoryId"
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
            v-model="editForm.tagValues"
            multiple
            filterable
            allow-create
            default-first-option
            placeholder="选择已有标签或输入新标签"
            style="width: 100%"
          >
            <el-option v-for="tag in allTagList" :key="tag.id" :label="tag.name" :value="'id:' + tag.id">
              <span style="display: flex; align-items: center; gap: 6px;">
                <span style="width: 12px; height: 12px; border-radius: 2px; display: inline-block;" :style="{ backgroundColor: tag.color }"></span>
                {{ tag.name }}
              </span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="密级" prop="secretLevel">
          <el-select v-model="editForm.secretLevel" placeholder="请选择密级" style="width: 100%">
            <el-option v-for="lv in levelList" :key="lv.level" :label="lv.name" :value="lv.level">
              <span style="display: flex; align-items: center; gap: 6px;">
                <span style="width: 12px; height: 12px; border-radius: 2px; display: inline-block;" :style="{ backgroundColor: lv.color }"></span>
                {{ lv.name }}
              </span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="数据分类" prop="dataCategoryId">
          <el-select v-model="editForm.dataCategoryId" placeholder="请选择数据分类" clearable style="width: 100%">
            <el-option v-for="cat in dataCategoryList" :key="cat.id" :label="cat.name" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="摘要" prop="summary">
          <el-input v-model="editForm.summary" type="textarea" :rows="3" placeholder="请输入文档摘要" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="editForm.status">
            <el-radio :label="0">草稿</el-radio>
            <el-radio :label="1">已发布</el-radio>
            <el-radio :label="2">已归档</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleEditSubmit" :loading="editSubmitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- 上传文档对话框 -->
    <el-dialog v-model="uploadDialogVisible" title="上传文档" width="650px" destroy-on-close>
      <el-upload
        ref="uploadRef"
        drag
        :action="uploadUrl"
        :headers="uploadHeaders"
        :auto-upload="false"
        :limit="1"
        :on-change="handleFileChange"
        :before-upload="beforeUpload"
        accept=".pdf,.doc,.docx,.txt,.md,.csv,.json,.xml,.jpg,.jpeg,.png,.gif,.bmp,.webp,.svg,.mp3,.wav,.ogg,.flac,.mp4,.webm,.avi,.mov,.zip,.rar,.7z,.xls,.xlsx,.ppt,.pptx"
      >
        <el-icon class="el-icon--upload"><upload-filled /></el-icon>
        <div class="el-upload__text">拖拽文件到此处或 <em>点击上传</em></div>
        <template #tip>
          <div class="el-upload__tip">
            支持格式：文档(pdf/doc/docx/txt/md) | 图片(jpg/png/gif) | 音视频(mp3/mp4/wav/webm) | 其他(zip/xls/ppt等)，单个文件不超过 50MB
          </div>
        </template>
      </el-upload>
      <el-form
        v-if="uploadSelectedFile"
        ref="uploadFormRef"
        :model="uploadForm"
        :rules="uploadFormRules"
        label-width="100px"
        style="margin-top: 20px; padding: 16px; background: #f5f7fa; border-radius: 4px;"
      >
        <el-form-item label="文档标题" prop="title">
          <el-input v-model="uploadForm.title" placeholder="请输入文档标题" @blur="triggerAiTagSuggest" />
        </el-form-item>
        <el-form-item label="所属分类" prop="categoryId">
          <el-tree-select
            v-model="uploadForm.categoryId"
            :data="categoryTreeData"
            :props="{ label: 'name', value: 'id', children: 'children' }"
            placeholder="请选择分类"
            clearable
            check-strictly
            style="width: 100%"
            @change="triggerRuleMatch"
          />
        </el-form-item>
        <el-form-item label="标签" prop="tagIds">
          <el-select
            v-model="uploadForm.tagValues"
            multiple
            filterable
            allow-create
            default-first-option
            placeholder="选择已有标签或输入新标签"
            style="width: 100%"
            @change="handleUploadTagChange"
          >
            <el-option v-for="tag in allTagList" :key="tag.id" :label="tag.name" :value="'id:' + tag.id">
              <span style="display: flex; align-items: center; gap: 6px;">
                <span style="width: 12px; height: 12px; border-radius: 2px; display: inline-block;" :style="{ backgroundColor: tag.color }"></span>
                {{ tag.name }}
              </span>
            </el-option>
          </el-select>
          <div style="font-size: 12px; color: #909399; margin-top: 4px;">可直接输入新标签名称，回车创建</div>
          <!-- AI 标签推荐 -->
          <div v-if="aiSuggestedTags.length > 0" style="margin-top: 8px; padding: 8px; background: #f0f5ff; border-radius: 4px; border: 1px solid #d9ecff;">
            <div style="font-size: 12px; color: #409EFF; margin-bottom: 6px; display: flex; align-items: center; gap: 4px;">
              AI 智能推荐标签（点击添加）
            </div>
            <div style="display: flex; flex-wrap: wrap; gap: 6px;">
              <el-tag
                v-for="tag in aiSuggestedTags"
                :key="tag"
                size="small"
                type="primary"
                effect="plain"
                style="cursor: pointer;"
                @click="addAiTag(tag)"
              >
                {{ tag }}
              </el-tag>
            </div>
          </div>
          <div v-if="aiFileSuggestedTags.length > 0" style="margin-top: 8px; padding: 8px; background: #f0f9eb; border-radius: 4px; border: 1px solid #e1f3d8;">
            <div style="font-size: 12px; color: #67C23A; margin-bottom: 6px;">
              基于文档内容的推荐标签（点击添加）
            </div>
            <div style="display: flex; flex-wrap: wrap; gap: 6px;">
              <el-tag
                v-for="tag in aiFileSuggestedTags"
                :key="tag"
                size="small"
                type="success"
                effect="plain"
                style="cursor: pointer;"
                @click="addAiFileTag(tag)"
              >
                {{ tag }}
              </el-tag>
            </div>
          </div>
          <div style="margin-top: 6px;">
            <el-button
              size="small"
              type="primary"
              plain
              :loading="aiFileTagLoading"
              :disabled="!uploadSelectedFile"
              @click="triggerAiFileTagSuggest"
            >
              {{ aiFileTagLoading ? '分析中...' : 'AI 分析文档内容提取标签' }}
            </el-button>
            <span v-if="!uploadSelectedFile" style="font-size: 12px; color: #909399; margin-left: 8px;">请先选择文件</span>
          </div>
          <div v-if="aiTagLoading" style="margin-top: 6px; font-size: 12px; color: #909399;">
            AI 正在分析文档，推荐标签中...
          </div>
        </el-form-item>
        <el-form-item label="密级" prop="secretLevel">
          <div style="width: 100%;">
            <el-select v-model="uploadForm.secretLevel" placeholder="请选择密级" style="width: 100%">
              <el-option v-for="lv in levelList" :key="lv.level" :label="lv.name" :value="lv.level">
                <span style="display: flex; align-items: center; gap: 6px;">
                  <span style="width: 12px; height: 12px; border-radius: 2px; display: inline-block;" :style="{ backgroundColor: lv.color }"></span>
                  {{ lv.name }}
                </span>
              </el-option>
            </el-select>
            <div v-if="suggestedLevel > 0" style="font-size: 12px; color: #E6A23C; margin-top: 4px;">
              系统建议密级：{{ getSuggestedLevelName() }}
              <span v-if="suggestedReason" style="color: #909399;">（{{ suggestedReason }}）</span>
              <span style="color: #909399;"> — 可手动修改</span>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="数据分类" prop="dataCategoryId">
          <el-select v-model="uploadForm.dataCategoryId" placeholder="请选择数据分类（按 GB/T 43697 标准分类）" clearable style="width: 100%" @change="handleDataCategoryChange">
            <el-option v-for="cat in dataCategoryList" :key="cat.id" :label="cat.name" :value="cat.id" />
          </el-select>
          <div v-if="dataCategoryHint" style="font-size: 12px; color: #409EFF; margin-top: 4px;">
            {{ dataCategoryHint }}
          </div>
        </el-form-item>
        <el-form-item label="摘要" prop="summary">
          <el-input v-model="uploadForm.summary" type="textarea" :rows="3" placeholder="请输入文档摘要" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="uploadForm.status">
            <el-radio :label="0">草稿</el-radio>
            <el-radio :label="1">已发布</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="uploadDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleUploadSubmit" :loading="uploadSubmitting">提交上传</el-button>
      </template>
    </el-dialog>

    <!-- 批量修改密级弹窗 -->
    <el-dialog v-model="batchSecretLevelVisible" title="批量修改密级" width="400px">
      <el-form label-width="80px">
        <el-form-item label="已选文档">
          <span>{{ selectedRows.length }} 篇文档</span>
        </el-form-item>
        <el-form-item label="目标密级">
          <el-select v-model="batchSecretLevelValue" placeholder="请选择密级" style="width: 100%">
            <el-option v-for="lv in levelList" :key="lv.level" :label="lv.name" :value="lv.level">
              <span style="display: flex; align-items: center; gap: 6px;">
                <span style="width: 12px; height: 12px; border-radius: 2px; display: inline-block;" :style="{ backgroundColor: lv.color }"></span>
                {{ lv.name }}
              </span>
            </el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="batchSecretLevelVisible = false">取消</el-button>
        <el-button type="primary" @click="handleBatchSecretLevelSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 批量修改分类弹窗 -->
    <el-dialog v-model="batchCategoryVisible" title="批量修改分类" width="400px">
      <el-form label-width="80px">
        <el-form-item label="已选文档">
          <span>{{ selectedRows.length }} 篇文档</span>
        </el-form-item>
        <el-form-item label="目标分类">
          <el-tree-select
            v-model="batchCategoryValue"
            :data="categoryTreeData"
            :props="{ label: 'name', value: 'id', children: 'children' }"
            placeholder="请选择分类"
            check-strictly
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="batchCategoryVisible = false">取消</el-button>
        <el-button type="primary" @click="handleBatchCategorySubmit">确定</el-button>
      </template>
    </el-dialog>
  </ContentWrap>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules, type UploadProps } from 'element-plus'
import { Upload, UploadFilled, Search, Loading } from '@element-plus/icons-vue'
import {
  getDocumentPage,
  deleteDocument,
  batchDeleteDocument,
  batchUpdateSecretLevel,
  batchUpdateCategory,
  getDocument,
  viewDocument,
  updateDocument,
  createDocument,
  uploadDocumentFile,
  getCategoryTree,
  getTagList,
  suggestTags,
  suggestTagsFromFile,
  getVectorizationStatus,
  getDocumentSegments,
  updateSegment,
  updateSegmentStatus
} from '@/api/document/document'
import type { DocumentCategoryVO, DocumentTagVO, SegmentVO, VectorizationStatusVO } from '@/api/document/document'
import { getRelatedDocuments, type RelatedDocumentVO } from '@/api/knowledge-graph/graph'
import { getClassifyLevelList, getDataCategoryList, matchClassifyRulesDetail, type ClassifyLevelVO, type DataCategoryVO } from '@/api/classify/classify'
import { getAccessToken } from '@/utils/auth'
import DocPreview from './components/DocPreview.vue'

const loading = ref(false)
const documentList = ref<any[]>([])
const total = ref(0)
const detailDialogVisible = ref(false)
const currentDocument = ref<any>(null)
const detailActiveTab = ref('info')

// 分段管理状态
const vectorStatus = ref<VectorizationStatusVO>({ status: 'none', totalSegments: 0, totalTokens: 0 })
const segmentList = ref<SegmentVO[]>([])
const relatedDocs = ref<RelatedDocumentVO[]>([])
const relatedDocsLoading = ref(false)
const segmentEditVisible = ref(false)
const segmentEditContent = ref('')
const segmentEditId = ref(0)
const segmentEditSubmitting = ref(false)

const previewDialogVisible = ref(false)
const previewDoc = ref<any>(null)

const categoryTreeData = ref<DocumentCategoryVO[]>([])
const allTagList = ref<DocumentTagVO[]>([])
const levelList = ref<ClassifyLevelVO[]>([])
const dataCategoryList = ref<DataCategoryVO[]>([])

const queryParams = reactive({
  title: '',
  categoryId: undefined as number | undefined,
  tagId: undefined as number | undefined,
  secretLevel: undefined as number | undefined,
  dataCategoryId: undefined as number | undefined,
  status: undefined as number | undefined,
  pageNo: 1,
  pageSize: 10
})

// ========== 搜索相关 ==========
const showSearchHistory = ref(false)
const searchHistory = ref<string[]>([])
let searchTimer: ReturnType<typeof setTimeout> | null = null

// 加载搜索历史
const loadSearchHistory = () => {
  try {
    const saved = localStorage.getItem('documentSearchHistory')
    searchHistory.value = saved ? JSON.parse(saved) : []
  } catch { searchHistory.value = [] }
}

// 保存搜索历史
const saveSearchHistory = (keyword: string) => {
  if (!keyword.trim()) return
  const list = searchHistory.value.filter(k => k !== keyword)
  list.unshift(keyword)
  searchHistory.value = list.slice(0, 10)
  localStorage.setItem('documentSearchHistory', JSON.stringify(searchHistory.value))
}

// 清空搜索历史
const clearSearchHistory = () => {
  searchHistory.value = []
  localStorage.removeItem('documentSearchHistory')
}

// 应用搜索历史
const applySearchHistory = (keyword: string) => {
  queryParams.title = keyword
  showSearchHistory.value = false
  handleQuery()
}

// 搜索输入（即时搜索 debounce）
const handleSearchInput = () => {
  if (searchTimer) clearTimeout(searchTimer)
  searchTimer = setTimeout(() => {
    queryParams.pageNo = 1
    getDocumentList()
  }, 500)
}

// 搜索提交（回车）
const handleSearchSubmit = () => {
  if (queryParams.title.trim()) {
    saveSearchHistory(queryParams.title.trim())
  }
  showSearchHistory.value = false
  handleQuery()
}

// 搜索框失焦
const handleSearchBlur = () => {
  setTimeout(() => { showSearchHistory.value = false }, 200)
}

// ========== 编辑相关 ==========
const editDialogVisible = ref(false)
const editSubmitting = ref(false)
const editFormRef = ref<FormInstance>()
const editForm = reactive({
  id: 0 as number,
  title: '',
  summary: '',
  categoryId: undefined as number | undefined,
  tagValues: [] as string[],  // 'id:xxx' 表示已有标签，纯文本表示新标签
  secretLevel: undefined as number | undefined,
  dataCategoryId: undefined as number | undefined,
  status: 0 as number
})
const editFormRules: FormRules = {
  title: [{ required: true, message: '请输入文档标题', trigger: 'blur' }]
}

// ========== 上传弹窗相关 ==========
const uploadDialogVisible = ref(false)
const uploadSubmitting = ref(false)
const uploadFormRef = ref<FormInstance>()
const uploadRef = ref()
const uploadSelectedFile = ref<File | null>(null)
const uploadForm = reactive({
  title: '',
  summary: '',
  status: 0 as number,
  categoryId: undefined as number | undefined,
  tagValues: [] as string[],  // 'id:xxx' 表示已有标签，纯文本表示新标签
  secretLevel: undefined as number | undefined,
  dataCategoryId: undefined as number | undefined,
  fileName: '',
  fileSize: 0,
  fileType: ''
})
const uploadFormRules: FormRules = {
  title: [{ required: true, message: '请输入文档标题', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

// ========== 标签值解析辅助 ==========
/**
 * 将 tagValues 数组分离为 tagIds（已有标签）和 tagNames（新标签名称）
 * tagValues 中的 'id:xxx' 表示已有标签ID，其他纯文本为新标签名称
 */
const parseTagValues = (tagValues: string[]): { tagIds: number[], tagNames: string[] } => {
  const tagIds: number[] = []
  const tagNames: string[] = []
  for (const val of tagValues) {
    if (val.startsWith('id:')) {
      const id = parseInt(val.substring(3))
      if (!isNaN(id)) tagIds.push(id)
    } else if (val.trim()) {
      tagNames.push(val.trim())
    }
  }
  return { tagIds, tagNames }
}

// 上传弹窗标签变化处理（防止重复输入已有标签名称）
const handleUploadTagChange = (values: string[]) => {
  // 无需额外处理，submit 时 parseTagValues 自动分离
}

// 规则匹配建议密级 + 匹配原因
const suggestedLevel = ref(0)
const suggestedReason = ref('')
let ruleMatchTimer: ReturnType<typeof setTimeout> | null = null
const dataCategoryHint = ref('')

// 数据分类变更时，自动推荐密级并显示合规提示
const handleDataCategoryChange = (val: number | undefined) => {
  if (!val) {
    dataCategoryHint.value = ''
    triggerRuleMatch()
    return
  }
  const cat = dataCategoryList.value.find(c => c.id === val)
  if (cat && cat.defaultSecretLevel) {
    const levelName = levelList.value.find(l => l.level === cat.defaultSecretLevel)?.name || ''
    dataCategoryHint.value = `根据 GB/T 43697 标准，"${cat.name}" 建议密级：${levelName}`
    if (!uploadForm.secretLevel || uploadForm.secretLevel <= 1) {
      uploadForm.secretLevel = cat.defaultSecretLevel
    }
  } else {
    dataCategoryHint.value = ''
  }
  triggerRuleMatch()
}

const getSuggestedLevelName = () => {
  const lv = levelList.value.find(l => l.level === suggestedLevel.value)
  return lv?.name || ''
}

// 触发规则匹配（分类/数据分类/标题变化时）
const triggerRuleMatch = () => {
  if (ruleMatchTimer) clearTimeout(ruleMatchTimer)
  ruleMatchTimer = setTimeout(async () => {
    try {
      const result = await matchClassifyRulesDetail({
        content: uploadForm.title,
        fileType: uploadForm.fileType,
        categoryId: uploadForm.categoryId,
        dataCategoryId: uploadForm.dataCategoryId
      })
      if (result && result.level > 0) {
        suggestedLevel.value = result.level
        suggestedReason.value = result.reason || ''
        if (!uploadForm.secretLevel || uploadForm.secretLevel <= 1) {
          uploadForm.secretLevel = result.level
        }
      } else {
        suggestedLevel.value = 0
        suggestedReason.value = ''
      }
    } catch (e) {
      console.error('规则匹配失败', e)
    }
  }, 600)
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
    allTagList.value = await getTagList({ status: 0 }) || []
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

// 获取密级颜色
const getLevelColor = (level: number) => {
  const lv = levelList.value.find(l => l.level === level)
  return lv?.color || '#999'
}

// 获取文档列表
const getDocumentList = async () => {
  loading.value = true
  try {
    const data = await getDocumentPage(queryParams)
    documentList.value = data.list || []
    total.value = data.total || 0
  } catch (error) {
    console.error('获取文档列表失败:', error)
    ElMessage.error('获取文档列表失败!')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleQuery = () => {
  queryParams.pageNo = 1
  getDocumentList()
}

// 重置
const handleReset = () => {
  queryParams.title = ''
  queryParams.categoryId = undefined
  queryParams.tagId = undefined
  queryParams.secretLevel = undefined
  queryParams.dataCategoryId = undefined
  queryParams.status = undefined
  queryParams.pageNo = 1
  queryParams.pageSize = 10
  getDocumentList()
}

// 上传文档（弹窗）
const handleUpload = () => {
  uploadSelectedFile.value = null
  uploadForm.title = ''
  uploadForm.summary = ''
  uploadForm.status = 0
  uploadForm.categoryId = undefined
  uploadForm.tagValues = []
  uploadForm.secretLevel = undefined
  uploadForm.dataCategoryId = undefined
  uploadForm.fileName = ''
  uploadForm.fileSize = 0
  uploadForm.fileType = ''
  suggestedLevel.value = 0
  suggestedReason.value = ''
  aiSuggestedTags.value = []
  aiFileSuggestedTags.value = []
  uploadDialogVisible.value = true
}

// ========== AI 标签推荐 ==========
const aiSuggestedTags = ref<string[]>([])
const aiTagLoading = ref(false)

const triggerAiTagSuggest = async () => {
  if (!uploadForm.title || uploadForm.title.trim().length < 2) {
    aiSuggestedTags.value = []
    return
  }
  // 过滤掉已选标签
  const existingTagNames = uploadForm.tagValues.map(v => v.replace(/^id:\d+$/, ''))
  aiSuggestedTags.value = aiSuggestedTags.value.filter(t => !existingTagNames.includes(t))
  if (aiSuggestedTags.value.length > 0) return // 已有推荐则不重复请求

  aiTagLoading.value = true
  try {
    const tags = await suggestTags({
      title: uploadForm.title,
      summary: uploadForm.summary || undefined
    })
    if (tags && Array.isArray(tags)) {
      // 过滤掉已选标签
      aiSuggestedTags.value = tags.filter(t => !uploadForm.tagValues.includes(t))
    }
  } catch (e) {
    console.warn('AI 标签推荐失败', e)
  } finally {
    aiTagLoading.value = false
  }
}

const addAiTag = (tag: string) => {
  if (!uploadForm.tagValues.includes(tag)) {
    uploadForm.tagValues.push(tag)
  }
  aiSuggestedTags.value = aiSuggestedTags.value.filter(t => t !== tag)
}

// ========== AI 文档内容标签推荐 ==========
const aiFileSuggestedTags = ref<string[]>([])
const aiFileTagLoading = ref(false)

const triggerAiFileTagSuggest = async () => {
  if (!uploadSelectedFile.value) return
  aiFileTagLoading.value = true
  aiFileSuggestedTags.value = []
  try {
    const tags = await suggestTagsFromFile(uploadSelectedFile.value, uploadForm.title || undefined)
    if (tags && Array.isArray(tags)) {
      // 过滤掉已选标签
      const existing = [...uploadForm.tagValues, ...aiSuggestedTags.value]
      aiFileSuggestedTags.value = tags.filter(t => !existing.includes(t))
    }
  } catch (e) {
    console.warn('AI 文档内容分析失败', e)
  } finally {
    aiFileTagLoading.value = false
  }
}

const addAiFileTag = (tag: string) => {
  if (!uploadForm.tagValues.includes(tag)) {
    uploadForm.tagValues.push(tag)
  }
  aiFileSuggestedTags.value = aiFileSuggestedTags.value.filter(t => t !== tag)
}

// 上传文件选择变化
const handleFileChange: UploadProps['onChange'] = (uploadFile) => {
  if (uploadFile.raw) {
    uploadSelectedFile.value = uploadFile.raw
    uploadForm.title = uploadFile.name.split('.')[0]
    uploadForm.fileName = uploadFile.name
    uploadForm.fileSize = uploadFile.size || 0
    uploadForm.fileType = uploadFile.name.split('.').pop() || ''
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

// 提交上传
const handleUploadSubmit = async () => {
  if (!uploadFormRef.value) return
  await uploadFormRef.value.validate(async (valid) => {
    if (!valid) return false
    if (!uploadSelectedFile.value) {
      ElMessage.warning('请选择要上传的文件!')
      return false
    }
    uploadSubmitting.value = true
    try {
      // 第1步：上传文件到存储
      const formData = new FormData()
      formData.append('file', uploadSelectedFile.value)
      const filePath = await uploadDocumentFile(formData)
      // 第2步：分离标签值为已有标签ID和新标签名称
      const { tagIds, tagNames } = parseTagValues(uploadForm.tagValues)
      // 第3步：创建文档记录
      await createDocument({
        title: uploadForm.title,
        summary: uploadForm.summary,
        status: uploadForm.status,
        categoryId: uploadForm.categoryId,
        secretLevel: uploadForm.secretLevel,
        dataCategoryId: uploadForm.dataCategoryId,
        tagIds,
        tagNames,
        filePath: filePath,
        fileName: uploadForm.fileName,
        fileSize: uploadForm.fileSize,
        fileType: uploadForm.fileType
      } as any)
      ElMessage.success('文档上传成功!')
      uploadDialogVisible.value = false
      getDocumentList()
    } catch (error) {
      console.error('上传失败:', error)
      ElMessage.error('文档上传失败!')
    } finally {
      uploadSubmitting.value = false
    }
  })
}

// 编辑文档
const handleEdit = async (row: any) => {
  try {
    const data = await getDocument(row.id)
    editForm.id = data.id
    editForm.title = data.title || ''
    editForm.summary = data.summary || ''
    editForm.categoryId = data.categoryId
    editForm.secretLevel = data.secretLevel
    editForm.dataCategoryId = data.dataCategoryId
    editForm.status = data.status
    editForm.tagValues = data.tags ? data.tags.map((t: any) => 'id:' + t.id) : []
    editDialogVisible.value = true
  } catch (error) {
    console.error('获取文档详情失败:', error)
    ElMessage.error('获取文档详情失败!')
  }
}

// 提交编辑
const handleEditSubmit = async () => {
  if (!editFormRef.value) return
  await editFormRef.value.validate(async (valid) => {
    if (!valid) return false
    editSubmitting.value = true
    try {
      const { tagIds, tagNames } = parseTagValues(editForm.tagValues)
      await updateDocument({
        id: editForm.id,
        title: editForm.title,
        summary: editForm.summary,
        categoryId: editForm.categoryId,
        secretLevel: editForm.secretLevel,
        dataCategoryId: editForm.dataCategoryId,
        status: editForm.status,
        tagIds,
        tagNames
      })
      ElMessage.success('文档更新成功!')
      editDialogVisible.value = false
      getDocumentList()
    } catch (error) {
      console.error('更新文档失败:', error)
      ElMessage.error('更新文档失败!')
    } finally {
      editSubmitting.value = false
    }
  })
}

// 查看文档
const handleView = async (id: number) => {
  try {
    await viewDocument(id)
    const data = await getDocument(id)
    currentDocument.value = data
    detailActiveTab.value = 'info'
    // 重置分段状态
    vectorStatus.value = { status: 'none', totalSegments: 0, totalTokens: 0 }
    segmentList.value = []
    relatedDocs.value = []
    detailDialogVisible.value = true
    getDocumentList()
  } catch (error) {
    console.error('查看文档失败:', error)
    ElMessage.error('查看文档失败!')
  }
}

// 切换详情 Tab
const handleDetailTabChange = async (tab: string) => {
  if (tab === 'segments' && currentDocument.value) {
    await loadSegmentData(currentDocument.value.id)
  }
  if (tab === 'related' && currentDocument.value) {
    await loadRelatedDocs(currentDocument.value.id)
  }
}

// 加载相关文档
const loadRelatedDocs = async (docId: number) => {
  relatedDocsLoading.value = true
  relatedDocs.value = []
  try {
    const res = await getRelatedDocuments(docId, 10)
    relatedDocs.value = (res as any) || []
  } catch (error) {
    console.error('加载相关文档失败:', error)
  } finally {
    relatedDocsLoading.value = false
  }
}

// 加载分段数据
const loadSegmentData = async (docId: number) => {
  try {
    const [statusRes, segRes] = await Promise.all([
      getVectorizationStatus(docId),
      getDocumentSegments(docId, 1, 50)
    ])
    vectorStatus.value = statusRes
    segmentList.value = segRes?.list || []
    segmentTotal.value = segRes?.total || 0
  } catch (error) {
    console.error('加载分段数据失败:', error)
  }
}

// 编辑分段
const handleEditSegment = (row: SegmentVO) => {
  segmentEditId.value = row.id
  segmentEditContent.value = row.content
  segmentEditVisible.value = true
}

// 提交分段编辑
const submitSegmentEdit = async () => {
  segmentEditSubmitting.value = true
  try {
    await updateSegment({ id: segmentEditId.value, content: segmentEditContent.value })
    ElMessage.success('分段更新成功')
    segmentEditVisible.value = false
    if (currentDocument.value) {
      await loadSegmentData(currentDocument.value.id)
    }
  } catch (error) {
    console.error('更新分段失败:', error)
    ElMessage.error('更新分段失败')
  } finally {
    segmentEditSubmitting.value = false
  }
}

// 启用/禁用分段
const handleToggleSegment = async (row: SegmentVO) => {
  try {
    const newStatus = row.status === 0 ? 1 : 0
    await updateSegmentStatus({ id: row.id, status: newStatus })
    ElMessage.success(newStatus === 0 ? '已启用' : '已禁用')
    if (currentDocument.value) {
      await loadSegmentData(currentDocument.value.id)
    }
  } catch (error) {
    console.error('更新分段状态失败:', error)
    ElMessage.error('操作失败')
  }
}

// 快速预览文档
const handlePreview = async (row: any) => {
  previewDoc.value = row
  previewDialogVisible.value = true
  // 后台增加浏览次数（不阻塞UI）
  viewDocument(row.id).then(() => getDocumentList())
}

// 下载文档
const handleDownload = async (id: number) => {
  try {
    const baseUrl = (import.meta.env.VITE_BASE_URL || 'http://localhost:48080') +
      (import.meta.env.VITE_API_URL || '/admin-api')
    const token = getAccessToken()
    const res = await fetch(`${baseUrl}/document/document/download-file?id=${id}`, {
      headers: { 'Authorization': `Bearer ${token}`, 'tenant-id': '1' }
    })
    if (!res.ok) throw new Error('下载失败')
    const disposition = res.headers.get('Content-Disposition') || ''
    let fileName = 'download'
    const match = disposition.match(/filename\*?=(?:UTF-8''|"?)([^";]+)/i)
    if (match) fileName = decodeURIComponent(match[1].replace(/"/g, ''))
    const blob = await res.blob()
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = fileName
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    ElMessage.success('文档下载成功!')
    getDocumentList()
  } catch (error) {
    console.error('下载文档失败:', error)
    ElMessage.error('下载文档失败!')
  }
}

// 删除文档
const handleDelete = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除该文档吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteDocument(id)
    ElMessage.success('文档删除成功!')
    getDocumentList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除文档失败:', error)
      ElMessage.error('文档删除失败!')
    }
  }
}

// ========== 批量操作相关 ==========
const selectedRows = ref<any[]>([])
const batchSecretLevelVisible = ref(false)
const batchSecretLevelValue = ref<number | undefined>(undefined)
const batchCategoryVisible = ref(false)
const batchCategoryValue = ref<number | undefined>(undefined)

const handleSelectionChange = (rows: any[]) => {
  selectedRows.value = rows
}

const showBatchSecretLevel = () => {
  batchSecretLevelValue.value = undefined
  batchSecretLevelVisible.value = true
}

const showBatchCategory = () => {
  batchCategoryValue.value = undefined
  batchCategoryVisible.value = true
}

const handleBatchSecretLevelSubmit = async () => {
  if (!batchSecretLevelValue.value) {
    ElMessage.warning('请选择密级')
    return
  }
  try {
    await ElMessageBox.confirm(
      `确定要将选中的 ${selectedRows.value.length} 篇文档密级修改为「${levelList.value.find(l => l.level === batchSecretLevelValue.value)?.name || ''}」吗？`,
      '批量修改密级',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    const ids = selectedRows.value.map(r => r.id)
    await batchUpdateSecretLevel(ids, batchSecretLevelValue.value)
    ElMessage.success('批量修改密级成功!')
    batchSecretLevelVisible.value = false
    getDocumentList()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('批量修改密级失败:', e)
      ElMessage.error('批量修改密级失败!')
    }
  }
}

const handleBatchCategorySubmit = async () => {
  if (!batchCategoryValue.value) {
    ElMessage.warning('请选择分类')
    return
  }
  try {
    await ElMessageBox.confirm(
      `确定要将选中的 ${selectedRows.value.length} 篇文档分类修改吗？`,
      '批量修改分类',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    const ids = selectedRows.value.map(r => r.id)
    await batchUpdateCategory(ids, batchCategoryValue.value)
    ElMessage.success('批量修改分类成功!')
    batchCategoryVisible.value = false
    getDocumentList()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('批量修改分类失败:', e)
      ElMessage.error('批量修改分类失败!')
    }
  }
}

const handleBatchDelete = async () => {
  try {
    await ElMessageBox.confirm(
      `确定要删除选中的 ${selectedRows.value.length} 篇文档吗？此操作不可恢复！`,
      '批量删除',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    const ids = selectedRows.value.map(r => r.id)
    await batchDeleteDocument(ids)
    ElMessage.success('批量删除成功!')
    getDocumentList()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('批量删除失败:', e)
      ElMessage.error('批量删除失败!')
    }
  }
}

// 格式化文件大小
const formatFileSize = (bytes: number) => {
  if (!bytes) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return (bytes / Math.pow(k, i)).toFixed(2) + ' ' + sizes[i]
}

// 文件类型图标
const getFileIcon = (fileType: string) => {
  const ext = (fileType || '').toLowerCase()
  const iconMap: Record<string, string> = {
    pdf: 'ep:document', doc: 'ep:document', docx: 'ep:document',
    xls: 'ep:document', xlsx: 'ep:document', ppt: 'ep:document', pptx: 'ep:document',
    txt: 'ep:document', md: 'ep:document', csv: 'ep:document', json: 'ep:document',
    jpg: 'ep:picture', jpeg: 'ep:picture', png: 'ep:picture', gif: 'ep:picture',
    bmp: 'ep:picture', webp: 'ep:picture', svg: 'ep:picture',
    mp3: 'ep:headset', wav: 'ep:headset', ogg: 'ep:headset', flac: 'ep:headset',
    mp4: 'ep:video-camera', webm: 'ep:video-camera', avi: 'ep:video-camera', mov: 'ep:video-camera',
    zip: 'ep:folder', rar: 'ep:folder', '7z': 'ep:folder'
  }
  return iconMap[ext] || 'ep:document'
}

const getFileColor = (fileType: string) => {
  const ext = (fileType || '').toLowerCase()
  const colorMap: Record<string, string> = {
    pdf: '#F56C6C', doc: '#409EFF', docx: '#409EFF',
    xls: '#67C23A', xlsx: '#67C23A', ppt: '#E6A23C', pptx: '#E6A23C',
    txt: '#909399', md: '#909399', csv: '#909399', json: '#909399',
    jpg: '#7C3AED', jpeg: '#7C3AED', png: '#7C3AED', gif: '#7C3AED',
    mp3: '#409EFF', wav: '#409EFF', mp4: '#F56C6C', webm: '#F56C6C',
    zip: '#E6A23C', rar: '#E6A23C'
  }
  return colorMap[ext] || '#909399'
}

const route = useRoute()

onMounted(async () => {
  loadCategoryTree()
  loadTagList()
  loadLevelList()
  loadDataCategoryList()
  loadSearchHistory()
  await getDocumentList()

  // 处理从搜索页跳转过来的 highlight 参数，自动打开文档详情
  const highlightId = route.query.highlight
  if (highlightId) {
    const id = Number(highlightId)
    if (!isNaN(id)) {
      handleView(id)
    }
  }
})
</script>

<style scoped lang="scss">
.search-form {
  margin-bottom: 20px;
}

.mb-4 {
  margin-bottom: 16px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.el-icon--upload {
  font-size: 48px;
  color: var(--el-text-color-placeholder);
  margin-bottom: 8px;
}

.search-history-dropdown {
  position: absolute;
  top: 100%;
  left: 0;
  z-index: 2000;
  width: 240px;
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  box-shadow: 0 2px 12px rgba(0,0,0,.1);
  margin-top: 4px;
}

.search-history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  font-size: 12px;
  color: #909399;
  border-bottom: 1px solid #f0f0f0;
}

.search-history-item {
  padding: 8px 12px;
  font-size: 13px;
  color: #606266;
  cursor: pointer;
  &:hover {
    background: #f5f7fa;
  }
}
</style>

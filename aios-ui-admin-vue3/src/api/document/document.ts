import request from '@/config/axios'

export interface DocumentVO {
  id: number
  title: string
  content?: string
  summary?: string
  categoryId?: number
  secretLevel?: number
  secretLevelName?: string
  filePath?: string
  fileName?: string
  fileSize?: number
  fileType?: string
  version: number
  status: number
  viewCount: number
  downloadCount: number
  publishTime?: string
  creator?: string
  createTime: string
  updater?: string
  updateTime: string
}

export interface DocumentCreateReqVO {
  title: string
  content?: string
  summary?: string
  categoryId?: number
  secretLevel?: number
  filePath?: string
  fileName?: string
  fileSize?: number
  fileType?: string
  status: number
  tagIds?: number[]
  tagNames?: string[]
}

export interface DocumentUpdateReqVO {
  id: number
  title?: string
  content?: string
  summary?: string
  categoryId?: number
  secretLevel?: number
  dataCategoryId?: number
  filePath?: string
  fileName?: string
  fileSize?: number
  fileType?: string
  status?: number
  tagIds?: number[]
  tagNames?: string[]
}

export interface DocumentPageReqVO {
  title?: string
  categoryId?: number
  secretLevel?: number
  status?: number
  pageNo: number
  pageSize: number
}

// 创建文档
export const createDocument = (data: DocumentCreateReqVO) => {
  return request.post({ url: `/document/document/create`, data })
}

// 更新文档
export const updateDocument = (data: DocumentUpdateReqVO) => {
  return request.put({ url: `/document/document/update`, data })
}

// 删除文档
export const deleteDocument = (id: number) => {
  return request.delete({ url: `/document/document/delete?id=` + id })
}

// 获得文档
export const getDocument = (id: number) => {
  return request.get<DocumentVO>({ url: `/document/document/get?id=` + id })
}

// 获得文档分页
export const getDocumentPage = (params: DocumentPageReqVO) => {
  return request.get({ url: `/document/document/page`, params })
}

// 上传文档文件
export const uploadDocumentFile = (data: FormData) => {
  return request.post({
    url: `/document/document/upload`,
    data,
    headersType: 'multipart/form-data'
  })
}

// 批量删除文档
export const batchDeleteDocument = (ids: number[]) => {
  return request.delete({ url: `/document/document/batch-delete`, data: { ids } })
}

// 批量修改密级
export const batchUpdateSecretLevel = (ids: number[], secretLevel: number) => {
  return request.put({ url: `/document/document/batch-update-secret-level`, data: { ids, secretLevel } })
}

// 批量修改分类
export const batchUpdateCategory = (ids: number[], categoryId: number) => {
  return request.put({ url: `/document/document/batch-update-category`, data: { ids, categoryId } })
}

// 浏览文档
export const viewDocument = (id: number) => {
  return request.post({ url: `/document/document/view?id=` + id })
}

// 下载文档
export const downloadDocument = (id: number) => {
  return request.post({ url: `/document/document/download?id=` + id })
}

// ==================== 文档分类 ====================

export interface DocumentCategoryVO {
  id: number
  name: string
  parentId: number
  sort: number
  description?: string
  status: number
  createTime: string
  children?: DocumentCategoryVO[]
}

export interface DocumentCategoryCreateReqVO {
  name: string
  parentId?: number
  sort?: number
  description?: string
  status?: number
}

export interface DocumentCategoryUpdateReqVO {
  id: number
  name: string
  parentId?: number
  sort?: number
  description?: string
  status?: number
}

// 创建分类
export const createCategory = (data: DocumentCategoryCreateReqVO) => {
  return request.post({ url: `/document/category/create`, data })
}

// 更新分类
export const updateCategory = (data: DocumentCategoryUpdateReqVO) => {
  return request.put({ url: `/document/category/update`, data })
}

// 删除分类
export const deleteCategory = (id: number) => {
  return request.delete({ url: `/document/category/delete?id=` + id })
}

// 获得分类
export const getCategory = (id: number) => {
  return request.get<DocumentCategoryVO>({ url: `/document/category/get?id=` + id })
}

// 获得分类列表
export const getCategoryList = () => {
  return request.get<DocumentCategoryVO[]>({ url: `/document/category/list` })
}

// 获得分类树形结构
export const getCategoryTree = () => {
  return request.get<DocumentCategoryVO[]>({ url: `/document/category/tree` })
}

// ==================== 文档标签 ====================

export interface DocumentTagVO {
  id: number
  name: string
  color: string
  sort: number
  status: number
  createTime: string
}

export interface DocumentTagCreateReqVO {
  name: string
  color?: string
  sort?: number
  status?: number
}

export interface DocumentTagUpdateReqVO {
  id: number
  name: string
  color?: string
  sort?: number
  status?: number
}

// 创建标签
export const createTag = (data: DocumentTagCreateReqVO) => {
  return request.post({ url: `/document/tag/create`, data })
}

// 更新标签
export const updateTag = (data: DocumentTagUpdateReqVO) => {
  return request.put({ url: `/document/tag/update`, data })
}

// 删除标签
export const deleteTag = (id: number) => {
  return request.delete({ url: `/document/tag/delete?id=` + id })
}

// 获得标签
export const getTag = (id: number) => {
  return request.get<DocumentTagVO>({ url: `/document/tag/get?id=` + id })
}

// 获得标签列表
export const getTagList = (params?: { name?: string; status?: number }) => {
  return request.get<DocumentTagVO[]>({ url: `/document/tag/list`, params })
}

// 绑定标签到文档
export const bindTag = (documentId: number, tagId: number) => {
  return request.post({ url: `/document/tag/bind?documentId=${documentId}&tagId=${tagId}` })
}

// 取消标签绑定
export const unbindTag = (documentId: number, tagId: number) => {
  return request.delete({ url: `/document/tag/unbind?documentId=${documentId}&tagId=${tagId}` })
}

// 获得文档关联的标签列表
export const getTagsByDocument = (documentId: number) => {
  return request.get<DocumentTagVO[]>({ url: `/document/tag/list-by-document?documentId=` + documentId })
}

export const suggestTags = (data: { title: string; summary?: string; content?: string }) => {
  return request.post<string[]>({ url: '/document/document/suggest-tags', data })
}

export const suggestTagsFromFile = (file: File, title?: string) => {
  const formData = new FormData()
  formData.append('file', file)
  if (title) {
    formData.append('title', title)
  }
  return request.post<string[]>({
    url: '/document/document/suggest-tags-from-file',
    data: formData,
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

// ==================== 文档分段管理 ====================

export interface VectorizationStatusVO {
  status: string // none / completed / processing / failed
  totalSegments: number
  totalTokens: number
  knowledgeDocumentId?: number
}

export interface SegmentVO {
  id: number
  content: string
  contentLength: number
  tokens: number
  vectorId: string
  status: number
  statusName: string
  retrievalCount: number
}

// 获取文档向量化状态
export const getVectorizationStatus = (id: number) => {
  return request.get<VectorizationStatusVO>({
    url: `/document/document/vectorization-status?id=` + id
  })
}

// 获取文档分段列表
export const getDocumentSegments = (id: number, pageNo: number = 1, pageSize: number = 10) => {
  return request.get({ url: `/document/document/segments`, params: { id, pageNo, pageSize } })
}

// 编辑分段内容
export const updateSegment = (data: { id: number; content: string }) => {
  return request.put({ url: `/document/document/segment/update`, data })
}

// 启用/禁用分段
export const updateSegmentStatus = (data: { id: number; status: number }) => {
  return request.put({ url: `/document/document/segment/status`, data })
}

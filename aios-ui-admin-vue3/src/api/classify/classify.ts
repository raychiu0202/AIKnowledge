import request from '@/config/axios'

// ==================== 数据分类（合规维度 - GB/T 43697） ====================

export interface DataCategoryVO {
  id: number
  name: string
  code: string
  parentId: number
  description?: string
  defaultSecretLevel?: number
  sort: number
  status: number
  createTime: string
}

export interface DataCategoryCreateReqVO {
  name: string
  code: string
  parentId?: number
  description?: string
  defaultSecretLevel?: number
  sort?: number
  status?: number
}

export interface DataCategoryUpdateReqVO {
  id: number
  name?: string
  description?: string
  defaultSecretLevel?: number
  sort?: number
  status?: number
}

// 创建数据分类
export const createDataCategory = (data: DataCategoryCreateReqVO) => {
  return request.post({ url: `/classify/data-category/create`, data })
}

// 更新数据分类
export const updateDataCategory = (data: DataCategoryUpdateReqVO) => {
  return request.put({ url: `/classify/data-category/update`, data })
}

// 删除数据分类
export const deleteDataCategory = (id: number) => {
  return request.delete({ url: `/classify/data-category/delete?id=` + id })
}

// 获取数据分类列表
export const getDataCategoryList = () => {
  return request.get<DataCategoryVO[]>({ url: `/classify/data-category/list` })
}

// ==================== 分级标准 ====================

export interface ClassifyLevelVO {
  id: number
  name: string
  level: number
  color: string
  description?: string
  protectionMeasures?: string
  status: number
  sort: number
  createTime: string
}

export interface ClassifyLevelCreateReqVO {
  name: string
  level: number
  color?: string
  description?: string
  protectionMeasures?: string
  status?: number
  sort?: number
}

export interface ClassifyLevelUpdateReqVO {
  id: number
  name?: string
  color?: string
  description?: string
  protectionMeasures?: string
  status?: number
  sort?: number
}

// 创建分级标准
export const createClassifyLevel = (data: ClassifyLevelCreateReqVO) => {
  return request.post({ url: `/classify/level/create`, data })
}

// 更新分级标准
export const updateClassifyLevel = (data: ClassifyLevelUpdateReqVO) => {
  return request.put({ url: `/classify/level/update`, data })
}

// 删除分级标准
export const deleteClassifyLevel = (id: number) => {
  return request.delete({ url: `/classify/level/delete?id=` + id })
}

// 获取分级标准
export const getClassifyLevel = (id: number) => {
  return request.get<ClassifyLevelVO>({ url: `/classify/level/get?id=` + id })
}

// 获取分级标准列表
export const getClassifyLevelList = () => {
  return request.get<ClassifyLevelVO[]>({ url: `/classify/level/list` })
}

// ==================== 分类规则 ====================

export interface ClassifyRuleVO {
  id: number
  name: string
  type: number
  matchCondition: string
  suggestLevel: number
  suggestLevelName?: string
  categoryId?: number
  categoryName?: string
  dataCategoryId?: number
  dataCategoryName?: string
  priority: number
  status: number
  description?: string
  createTime: string
}

export interface ClassifyRuleCreateReqVO {
  name: string
  type: number
  matchCondition: string
  suggestLevel: number
  categoryId?: number
  dataCategoryId?: number
  priority?: number
  enabled?: boolean
  description?: string
}

export interface ClassifyRuleUpdateReqVO {
  id: number
  name?: string
  matchCondition?: string
  suggestLevel?: number
  categoryId?: number
  dataCategoryId?: number
  priority?: number
  enabled?: boolean
  description?: string
}

export interface ClassifyRulePageReqVO {
  name?: string
  type?: number
  enabled?: boolean
  pageNo: number
  pageSize: number
}

// 创建分类规则
export const createClassifyRule = (data: ClassifyRuleCreateReqVO) => {
  return request.post({ url: `/classify/rule/create`, data })
}

// 更新分类规则
export const updateClassifyRule = (data: ClassifyRuleUpdateReqVO) => {
  return request.put({ url: `/classify/rule/update`, data })
}

// 删除分类规则
export const deleteClassifyRule = (id: number) => {
  return request.delete({ url: `/classify/rule/delete?id=` + id })
}

// 获取分类规则分页
export const getClassifyRulePage = (params: ClassifyRulePageReqVO) => {
  return request.get({ url: `/classify/rule/page`, params })
}

// 规则匹配（获取建议密级）
export const matchClassifyRules = (params: { content?: string; fileType?: string; categoryId?: number; dataCategoryId?: number }) => {
  return request.post<number>({ url: `/classify/rule/match`, params })
}

// 规则匹配（获取建议密级 + 匹配原因）
export const matchClassifyRulesDetail = (params: { content?: string; fileType?: string; categoryId?: number; dataCategoryId?: number }) => {
  return request.post<{ level: number; reason: string }>({ url: `/classify/rule/match-detail`, params })
}

// ==================== 分级标注 ====================

export interface ClassifyApplyReqVO {
  documentId: number
  secretLevel: number
  remark?: string
}

export interface ClassifyBatchReqVO {
  documentIds: number[]
  secretLevel: number
}

// 手动标注文档密级
export const markDocumentLevel = (data: ClassifyApplyReqVO) => {
  return request.post({ url: `/classify/apply/mark`, data })
}

// 批量标注文档密级
export const batchMarkDocuments = (data: ClassifyBatchReqVO) => {
  return request.post({ url: `/classify/apply/batch`, data })
}

// AI建议密级等级
export const suggestLevel = (documentId: number) => {
  return request.get<number>({ url: `/classify/apply/suggest?documentId=` + documentId })
}

// ==================== 审计日志 ====================

export interface ClassifyAuditVO {
  id: number
  action: string
  userId: number
  userName?: string
  documentId?: number
  documentTitle?: string
  oldLevel?: number
  oldLevelName?: string
  newLevel?: number
  newLevelName?: string
  detail?: string
  createTime: string
  approveStatus?: number
  approveUserId?: number
  approveUserName?: string
  approveTime?: string
  approveRemark?: string
}

export interface ClassifyAuditPageReqVO {
  action?: string
  userName?: string
  documentTitle?: string
  beginTime?: string
  endTime?: string
  pageNo: number
  pageSize: number
}

export interface ClassifyStatsVO {
  publicCount: number
  internalCount: number
  sensitiveCount: number
  importantCount: number
  coreCount: number
  unclassifiedCount: number
  todayOperationCount: number
}

// 获取审计日志分页
export const getClassifyAuditPage = (params: ClassifyAuditPageReqVO) => {
  return request.get({ url: `/classify/audit/page`, params })
}

// 获取分级统计数据
export const getClassifyStats = () => {
  return request.get<ClassifyStatsVO>({ url: `/classify/audit/stats` })
}

// 审批密级变更
export const approveAudit = (id: number, approved: boolean, remark?: string) => {
  return request.post({ url: `/classify/audit/approve?id=` + id + `&approved=` + approved + (remark ? `&remark=` + encodeURIComponent(remark) : '') })
}

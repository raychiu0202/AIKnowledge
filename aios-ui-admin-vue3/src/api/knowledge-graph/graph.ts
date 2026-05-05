import request from '@/config/axios'

/** 图谱节点 VO */
export interface GraphNodeVO {
  id: number
  entityType: string
  entityId: number
  name: string
  description?: string
  properties?: any
  color: string
  relationCount?: number
}

/** 图谱边 VO */
export interface GraphEdgeVO {
  source: number
  target: number
  relationType: string
  relationName?: string
  weight?: number
  properties?: any
}

/** 图谱统计 */
export interface GraphStats {
  totalNodes: number
  totalEdges: number
  nodeTypeCounts: Record<string, number>
}

/** 图谱可视化数据 VO */
export interface GraphVisualizationVO {
  nodes: GraphNodeVO[]
  edges: GraphEdgeVO[]
  stats?: GraphStats
}

/** 获取图谱可视化数据 */
export const getVisualizationData = (params: {
  keyword?: string
  entityTypes?: string[]
  relationTypes?: string[]
  limit?: number
}) => {
  return request.get({ url: '/graph/visualization', params })
}

/** 搜索图谱节点 */
export const searchNodes = (data: {
  keyword: string
  entityTypes?: string[]
  limit?: number
}) => {
  return request.post({ url: '/graph/search', data })
}

/** 查询节点详情及邻居 */
export const getNodeDetail = (id: number, depth?: number) => {
  return request.get({ url: `/graph/node/${id}`, params: { depth: depth ?? 1 } })
}

/** 查询最短路径 */
export const getShortestPath = (data: {
  fromNodeId: number
  toNodeId: number
  maxDepth?: number
}) => {
  return request.post({ url: '/graph/path', data })
}

/** 获取图谱统计信息 */
export const getStats = () => {
  return request.get({ url: '/graph/stats' })
}

/** 创建或更新节点 */
export const createOrUpdateNode = (data: {
  entityType: string
  entityId: number
  name: string
  properties?: string
}) => {
  return request.post({ url: '/graph/node', data })
}

/** 创建关系 */
export const createRelation = (data: {
  fromEntityType: string
  fromEntityId: number
  toEntityType: string
  toEntityId: number
  relationType: string
  weight?: number
  properties?: string
}) => {
  return request.post({ url: '/graph/relation', data })
}

/** 删除节点及其关系 */
export const deleteNode = (entityType: string, entityId: number) => {
  return request.delete({ url: '/graph/node', params: { entityType, entityId } })
}

/** 删除关系 */
export const deleteRelation = (id: number) => {
  return request.delete({ url: '/graph/relation', params: { id } })
}

/** 批量导入关系（CSV） */
export const importRelations = (file: File) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.upload({ url: '/graph/import', data: formData })
}

/** 触发全量文档同步到图谱 */
export const syncAllDocuments = () => {
  return request.post({ url: '/graph/sync-documents' })
}

/** 相关文档 VO */
export interface RelatedDocumentVO {
  docId: number
  title: string
  relevanceScore: number
  relationType: string
  relationLabel: string
  categoryName?: string
  summary?: string
  description?: string
}

/** 获取文档的相关文档 */
export const getRelatedDocuments = (docId: number, limit?: number) => {
  return request.get({ url: '/graph/related-documents', params: { docId, limit: limit ?? 10 } })
}

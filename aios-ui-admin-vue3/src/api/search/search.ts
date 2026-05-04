import request from '@/config/axios'

/** 搜索请求参数 */
export interface SearchReqVO {
  keyword?: string
  query?: string
  categoryIds?: number[]
  tags?: string[]
  secretLevel?: number
  alpha?: number
  pageNum?: number
  pageSize?: number
}

/** 搜索结果 */
export interface SearchResultVO {
  docId: number
  title: string
  content: string
  highlight?: string
  categoryName?: string
  tags?: string[]
  secretLevel?: number
  uploadTime: string
  score: number
  similarity?: number
}

/** 智能搜索结果 */
export interface SmartSearchRespVO {
  aiAnswer: string
  aiSources: string[]
  documents: SearchResultVO[]
  total: number
}

/** 搜索历史 */
export interface SearchHistoryVO {
  id: number
  keyword: string
  searchType: string
  resultCount: number
  searchTime: string
}

/** 关键词搜索 */
export const keywordSearch = (data: SearchReqVO) => {
  return request.post({ url: '/search/keyword', data })
}

/** 语义搜索 */
export const semanticSearch = (data: SearchReqVO) => {
  return request.post({ url: '/search/semantic', data })
}

/** 混合搜索 */
export const mixedSearch = (data: SearchReqVO) => {
  return request.post({ url: '/search/mixed', data })
}

/** 智能搜索（关键词 + AI 回答） */
export const smartSearch = (data: SearchReqVO) => {
  return request.post({ url: '/search/smart', data })
}

/** 同步索引 */
export const syncIndex = (syncType: string, docIds?: number[]) => {
  return request.post({ url: '/search/sync', params: { syncType, docIds: docIds?.join(',') } })
}

/** 获取搜索历史 */
export const getSearchHistory = (pageNum: number, pageSize: number) => {
  return request.get({ url: '/search/history', params: { pageNum, pageSize } })
}

/** 获取最近搜索 */
export const getRecentSearches = (limit: number) => {
  return request.get({ url: '/search/history/recent', params: { limit } })
}

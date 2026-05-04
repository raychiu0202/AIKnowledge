import request from '@/config/axios'

/** 文档统计 */
export interface DashboardStatsVO {
  totalDocs: number
  publishedDocs: number
  draftDocs: number
  monthlyNewDocs: number
  totalStorage: number
}

/** 最近文档 */
export interface DashboardRecentDocVO {
  id: number
  title: string
  categoryName?: string
  fileName?: string
  secretLevelName?: string
  status: number
  createTime: string
}

/** 分布统计 */
export interface DashboardDistributionVO {
  name: string
  count: number
}

/** 获取文档统计 */
export const getDashboardStats = () => {
  return request.get({ url: '/document/dashboard/stats' })
}

/** 获取最近文档 */
export const getDashboardRecentDocs = () => {
  return request.get({ url: '/document/dashboard/recent' })
}

/** 获取密级分布 */
export const getSecretLevelDistribution = () => {
  return request.get({ url: '/document/dashboard/secret-level-distribution' })
}

/** 获取文件类型分布 */
export const getFileTypeDistribution = () => {
  return request.get({ url: '/document/dashboard/file-type-distribution' })
}

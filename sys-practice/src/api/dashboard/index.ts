import http from '@/http/index.ts'

// 首页驾驶舱聚合数据
export const getDashboardStatApi = () => {
  return http.get('/api/dashboard/stat');
}

import http from '@/http/index.ts'
import {type LawyerCounsel} from "@/api/lawyerCounsel/LawyerCounsel.ts";

// 按律师ID查询顾问单位列表
export const getCounselListApi = (lawyerId: string | number) => {
  return http.get('/api/lawyerCounsel/getList', { lawyerId });
}

// 新增
export const addCounselApi = (data: LawyerCounsel) => {
  return http.post('/api/lawyerCounsel', data);
}

// 修改
export const editCounselApi = (data: LawyerCounsel) => {
  return http.put('/api/lawyerCounsel', data);
}

// 删除
export const deleteCounselApi = (id: number | string) => {
  return http.delete(`/api/lawyerCounsel/${id}`);
}

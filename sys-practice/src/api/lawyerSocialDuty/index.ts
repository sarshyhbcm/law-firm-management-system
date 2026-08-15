import http from '@/http/index.ts'
import {type LawyerSocialDuty} from "@/api/lawyerSocialDuty/LawyerSocialDuty.ts";

// 按律师ID查询社会职务列表
export const getDutyListApi = (lawyerId: string | number) => {
  return http.get('/api/lawyerSocialDuty/getList', { lawyerId });
}

// 新增
export const addDutyApi = (data: LawyerSocialDuty) => {
  return http.post('/api/lawyerSocialDuty', data);
}

// 修改
export const editDutyApi = (data: LawyerSocialDuty) => {
  return http.put('/api/lawyerSocialDuty', data);
}

// 删除
export const deleteDutyApi = (id: number | string) => {
  return http.delete(`/api/lawyerSocialDuty/${id}`);
}

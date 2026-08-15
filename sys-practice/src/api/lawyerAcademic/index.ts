import http from '@/http/index.ts'
import {type LawyerAcademic} from "@/api/lawyerAcademic/LawyerAcademic.ts";

// 按律师ID查询论文列表
export const getAcademicListApi = (lawyerId: string | number) => {
  return http.get('/api/lawyerAcademic/getList', { lawyerId });
}

// 新增
export const addAcademicApi = (data: LawyerAcademic) => {
  return http.post('/api/lawyerAcademic', data);
}

// 修改
export const editAcademicApi = (data: LawyerAcademic) => {
  return http.put('/api/lawyerAcademic', data);
}

// 删除
export const deleteAcademicApi = (id: number | string) => {
  return http.delete(`/api/lawyerAcademic/${id}`);
}

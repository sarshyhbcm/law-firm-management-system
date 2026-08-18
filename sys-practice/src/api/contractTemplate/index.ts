import http from '@/http/index.ts'
import {type ContractTemplate} from "@/api/contractTemplate/ContractTemplate.ts";

// 模板列表（可按类型筛选）
export const getTemplateListApi = (contractType?: string) => {
    return http.get('/api/contractTemplate/getList', {contractType});
}

export const addTemplateApi = (data: ContractTemplate) => {
    return http.post('/api/contractTemplate', data);
}

export const editTemplateApi = (data: ContractTemplate) => {
    return http.put('/api/contractTemplate', data);
}

export const deleteTemplateApi = (id: string | number) => {
    return http.delete(`/api/contractTemplate/${id}`);
}

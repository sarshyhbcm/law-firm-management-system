import http from '@/http/index.ts'
import {type JoinApply} from "@/api/joinApply/JoinApply.ts";

// 分页查询（姓名、状态筛选）
export const getJoinListApi = (params: any) => {
    return http.get('/api/joinApply/getList', params);
}

// 提交申请
export const addJoinApi = (data: JoinApply) => {
    return http.post('/api/joinApply', data);
}

// 修改（驳回后重新提交）
export const editJoinApi = (data: JoinApply) => {
    return http.put('/api/joinApply', data);
}

// 删除
export const deleteJoinApi = (id: string | number) => {
    return http.delete(`/api/joinApply/${id}`);
}

// 审核（通过/驳回）
export const auditJoinApi = (data: JoinApply) => {
    return http.put('/api/joinApply/audit', data);
}

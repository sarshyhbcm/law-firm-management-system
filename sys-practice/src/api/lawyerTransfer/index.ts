import http from '@/http/index.ts'
import {type LawyerTransfer} from "@/api/lawyerTransfer/LawyerTransfer.ts";

// 档案页：按律师ID查询
export const getTransferListApi = (lawyerId: string | number) => {
    return http.get('/api/lawyerTransfer/getList', { lawyerId });
}

// 审批页：查询待审核列表
export const getAuditListApi = () => {
    return http.get('/api/lawyerTransfer/getAuditList');
}

// 提交/新增
export const addTransferApi = (data: LawyerTransfer) => {
    return http.post('/api/lawyerTransfer', data);
}

// 修改（驳回后重新提交）
export const editTransferApi = (data: LawyerTransfer) => {
    return http.put('/api/lawyerTransfer', data);
}

// 删除
export const deleteTransferApi = (id: number | string) => {
    return http.delete(`/api/lawyerTransfer/${id}`);
}

// 审核（通过/驳回）
export const auditTransferApi = (data: LawyerTransfer) => {
    return http.put('/api/lawyerTransfer/audit', data);
}

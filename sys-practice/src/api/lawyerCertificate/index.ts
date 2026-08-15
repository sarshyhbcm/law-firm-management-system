import http from '@/http/index.ts'
import {type LawyerCertificate} from "@/api/lawyerCertificate/LawyerCertificate.ts";

// 按律师ID查询证书列表（逻辑外键：按 lawyerId 过滤）
export const getCertificateListApi = (lawyerId: string | number) => {
    return http.get('/api/lawyerCertificate/getList', { lawyerId });
}

// 新增
export const addCertificateApi = (data: LawyerCertificate) => {
    return http.post('/api/lawyerCertificate', data);
}

// 修改
export const editCertificateApi = (data: LawyerCertificate) => {
    return http.put('/api/lawyerCertificate', data);
}

// 删除
export const deleteCertificateApi = (id: number | string) => {
    return http.delete(`/api/lawyerCertificate/${id}`);
}

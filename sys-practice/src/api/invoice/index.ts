import http from '@/http/index.ts'
import {type Invoice} from "@/api/invoice/Invoice.ts";

// 分页查询（发票号、购买方、归档状态、年度）
export const getInvoiceListApi = (params: any) => {
    return http.get('/api/invoice/getList', params);
}

// 修改（关联律师/合同/归档都走这里）
export const editInvoiceApi = (data: Invoice) => {
    return http.put('/api/invoice', data);
}

// 删除
export const deleteInvoiceApi = (id: string | number) => {
    return http.delete(`/api/invoice/${id}`);
}

// Excel导入（year + 文件，返回成功/失败条数）
export const importInvoiceApi = (file: File, year: number, userId?: string) => {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('year', String(year));
    if (userId) {
        formData.append('userId', userId);
    }
    return http.upload('/api/invoice/import', formData);
}

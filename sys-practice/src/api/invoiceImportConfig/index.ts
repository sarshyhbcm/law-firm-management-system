import http from '@/http/index.ts'
import {type InvoiceImportConfig} from "@/api/invoiceImportConfig/InvoiceImportConfig.ts";

export const getConfigListApi = () => {
    return http.get('/api/invoiceImportConfig/getList');
}

export const addConfigApi = (data: InvoiceImportConfig) => {
    return http.post('/api/invoiceImportConfig', data);
}

export const editConfigApi = (data: InvoiceImportConfig) => {
    return http.put('/api/invoiceImportConfig', data);
}

export const deleteConfigApi = (id: string | number) => {
    return http.delete(`/api/invoiceImportConfig/${id}`);
}

import http from '@/http/index.ts'

export const getImportLogListApi = () => {
    return http.get('/api/invoiceImportLog/getList');
}

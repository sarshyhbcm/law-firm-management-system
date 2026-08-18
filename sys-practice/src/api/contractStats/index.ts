import http from '@/http/index.ts'

// 案件汇总统计
export const getCaseSummaryApi = (isInvoice?: number) => {
    return http.get('/api/contractStats/caseSummary', { isInvoice });
}

// 发票个人明细
export const getInvoiceDetailApi = (year?: number) => {
    return http.get('/api/contractStats/invoiceDetail', { year });
}

// 管理费统计
export const getManageFeeApi = () => {
    return http.get('/api/contractStats/manageFee');
}

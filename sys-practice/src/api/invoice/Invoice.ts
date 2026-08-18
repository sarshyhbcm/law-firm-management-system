export type Invoice = {
    id?: string;
    invoiceNo?: string;
    invoiceCode?: string;
    invoiceDate?: string;
    buyerName?: string;
    sellerName?: string;
    amount?: string | number;
    taxAmount?: string | number;
    totalAmount?: string | number;
    remark?: string;
    lawyerId?: string | number;
    contractId?: string | number;
    archiveUrl?: string;
    isArchived?: string | number;
    importBatch?: string;
    importYear?: string | number;
}

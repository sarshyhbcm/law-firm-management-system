export type InvoiceImportLog = {
    id?: string;
    year?: string | number;
    fileName?: string;
    fileUrl?: string;
    successCount?: string | number;
    failCount?: string | number;
    importUserId?: string | number;
    createTime?: string;
}

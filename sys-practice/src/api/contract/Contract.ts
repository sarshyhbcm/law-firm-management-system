export type Contract = {
    id?: string;
    contractNo?: string;
    contractType?: string;
    cause?: string;
    clientName?: string;
    lawyerId?: string | number;
    receiveDate?: string;
    signDate?: string;
    contractAmount?: string | number;
    manageFee?: string | number;
    invoiceAmount?: string | number;
    receiptAmount?: string | number;
    isInvoice?: string | number;
    payTime?: string;
    status?: string | number;
    contractPdfUrl?: string;
    remark?: string;
}

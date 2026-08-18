export type ContractFee = {
    id?: string;
    contractId?: string | number;
    lawyerId?: string | number;
    feeType?: string | number;   // 1开票 2收据
    amount?: string | number;
    feeTime?: string;
    invoiceNo?: string;
    remark?: string;
}

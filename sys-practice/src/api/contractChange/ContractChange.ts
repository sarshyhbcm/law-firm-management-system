export type ContractChange = {
    id?: string;
    contractId?: string | number;
    changeType?: string | number;   // 1追加 2退还
    amount?: string | number;
    oldContractAmount?: string | number;
    newContractAmount?: string | number;
    oldManageFee?: string | number;
    newManageFee?: string | number;
    explainUrl?: string;
    changeDate?: string;
}

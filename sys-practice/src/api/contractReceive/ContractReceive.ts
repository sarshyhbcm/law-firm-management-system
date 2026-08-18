export type ContractReceive = {
    id?: string;
    contractNo?: string;
    receiveDate?: string;
    receiver?: string;
    isReturned?: string | number;
    clientName?: string;
    contractType?: string;
    cause?: string;
    amount?: string | number;
  manageFee?: string | number;
  caseAmount?: string | number;
  isInvoice?: string | number;
  payTime?: string;
    directorFill?: string;
    remark?: string;
}

export type LawyerTransfer = {
    id?: string;
    lawyerId?: string | number;
    transferType?: string | number;   // 1转入 2转出
    oldOrg?: string;
    newOrg?: string;
    transferDate?: string;
    approvalFileUrl?: string;
    status?: string | number;         // 1待审核 2通过 3驳回
    rejectReason?: string;
    remark?: string;
}

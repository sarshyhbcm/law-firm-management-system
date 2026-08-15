export type Lawyer = {
    id: string;
    name: string;
    gender?: string | number;          // 单选：1男 / 0女
    nation?: string;
    birthDate?: string;
    graduateSchool?: string;
    major?: string;
    education?: string;
    politicalStatus?: string;
    partyTime?: string;
    idCard?: string;
    phone?: string;
    email?: string;
    address?: string;
    practiceCertNo?: string;
    qualificationGetDate?: string;
    businessSpecialty?: string;
    isPartner?: string | number;       // 1是 / 0否
    hireDate?: string;
    lawyerType?: string | number;      // 1专职 / 2兼职
    partTimeCompany?: string;
    isCpcOrCommittee?: string | number; // 1是 / 0否
    awardRecord?: string;
    punishRecord?: string;
    workStatus?: string | number;      // 1在职 / 0离职
    remark?: string;
    photoUrl?: string;
    resumeUrl?: string;
    firstSocialDate?: string;
    socialNo?: string;
}

export type LawyerParm = {
  currentPage:number;
  pageSize:number;
  name:string;
}

// 转所记录类型
export interface TransferRecord {
  id?: number
  lawyerId: number
  transferType: number
  oldOrg?: string
  newOrg?: string
  transferDate?: string
  approvalFileUrl?: string
  status: number
  remark?: string
}



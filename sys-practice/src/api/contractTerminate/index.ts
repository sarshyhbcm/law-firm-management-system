import http from '@/http/index.ts'
import {type ContractTerminate} from "@/api/contractTerminate/ContractTerminate.ts";

// 按合同查询解除记录
export const getTerminateListApi = (contractId: string | number) => {
    return http.get('/api/contractTerminate/getList', {contractId});
}

// 解除（后端自动清零收费金额）
export const addTerminateApi = (data: ContractTerminate) => {
    return http.post('/api/contractTerminate', data);
}

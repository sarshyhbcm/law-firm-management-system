import http from '@/http/index.ts'
import {type ContractFee} from "@/api/contractFee/ContractFee.ts";

// 按合同查询收费明细
export const getFeeListApi = (contractId: string | number) => {
    return http.get('/api/contractFee/getList', {contractId});
}

export const addFeeApi = (data: ContractFee) => {
    return http.post('/api/contractFee', data);
}

export const editFeeApi = (data: ContractFee) => {
    return http.put('/api/contractFee', data);
}

export const deleteFeeApi = (id: string | number) => {
    return http.delete(`/api/contractFee/${id}`);
}

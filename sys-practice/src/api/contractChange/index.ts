import http from '@/http/index.ts'
import {type ContractChange} from "@/api/contractChange/ContractChange.ts";

// 按合同查询变更记录
export const getChangeListApi = (contractId: string | number) => {
    return http.get('/api/contractChange/getList', {contractId});
}

// 变更（后端自动同步主表金额和管理费）
export const addChangeApi = (data: ContractChange) => {
    return http.post('/api/contractChange', data);
}

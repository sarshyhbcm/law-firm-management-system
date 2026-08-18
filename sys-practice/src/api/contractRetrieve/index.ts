import http from '@/http/index.ts'
import {type ContractRetrieve} from "@/api/contractRetrieve/ContractRetrieve.ts";

// 按合同查询收回记录
export const getRetrieveListApi = (contractId: string | number) => {
    return http.get('/api/contractRetrieve/getList', {contractId});
}

// 收回（后端自动更新PDF地址和状态）
export const addRetrieveApi = (data: ContractRetrieve) => {
    return http.post('/api/contractRetrieve', data);
}

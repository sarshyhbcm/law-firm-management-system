import http from '@/http/index.ts'
import {type ContractReceive} from "@/api/contractReceive/ContractReceive.ts";

// 分页查询（合同号、委托人搜索）
export const getReceiveListApi = (params: any) => {
    return http.get('/api/contractReceive/getList', params);
}

export const addReceiveApi = (data: ContractReceive) => {
    return http.post('/api/contractReceive', data);
}

export const editReceiveApi = (data: ContractReceive) => {
    return http.put('/api/contractReceive', data);
}

export const deleteReceiveApi = (id: string | number) => {
    return http.delete(`/api/contractReceive/${id}`);
}
// 领用记录转正式合同
export const toContractApi = (id: string | number) => {
    return http.post(`/api/contractReceive/toContract/${id}`);
}

// 合同补领：生成领用登记记录
export const toReceiveApi = (contractId: string | number) => {
    return http.post(`/api/contractReceive/fromContract/${contractId}`);
}

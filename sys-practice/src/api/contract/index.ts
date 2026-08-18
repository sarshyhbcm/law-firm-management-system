import http from '@/http/index.ts'
import {type Contract} from "@/api/contract/Contract.ts";

// 分页查询（合同号、类型、委托人搜索）
export const getContractListApi = (params: any) => {
    return http.get('/api/contract/getList', params);
}

// 根据ID查询详情
export const getContractApi = (id: string | number) => {
    return http.get(`/api/contract/${id}`);
}

// 新增
export const addContractApi = (data: Contract) => {
    return http.post('/api/contract', data);
}

// 修改
export const editContractApi = (data: Contract) => {
    return http.put('/api/contract', data);
}

// 删除
export const deleteContractApi = (id: string | number) => {
    return http.delete(`/api/contract/${id}`);
}

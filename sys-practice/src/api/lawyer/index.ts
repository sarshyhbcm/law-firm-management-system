import http from '@/http/index.ts'
import {type Lawyer,type LawyerParm} from "@/api/lawyer/Lawyer.ts";
// 新增
export const addApi = (lawyer:Lawyer)=>{
    return http.post('/api/lawyer',lawyer);
}

// 修改
export const editApi = (lawyer:Lawyer) => {
    return http.put('/api/lawyer',lawyer);
}

// 删除
export const deleteApi = (id:number)=>{
    return http.delete(`/api/lawyer/${id}`);
}
// 查询列表
export const getListApi = (searchParam:LawyerParm) => {
    return http.get('/api/lawyer/getList',searchParam)
}

// 根据ID查询律师档案
export const getLawyerApi = (id: string) => {
    return http.get(`/api/lawyer/${id}`);
}

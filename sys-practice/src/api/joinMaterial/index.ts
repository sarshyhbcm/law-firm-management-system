import http from '@/http/index.ts'
import {type JoinMaterial} from "@/api/joinMaterial/JoinMaterial.ts";

// 按申请ID查询材料
export const getMaterialListApi = (applyId: string | number) => {
    return http.get('/api/joinMaterial/getList', {applyId});
}

// 上传一类材料
export const addMaterialApi = (data: JoinMaterial) => {
    return http.post('/api/joinMaterial', data);
}

// 删除材料
export const deleteMaterialApi = (id: string | number) => {
    return http.delete(`/api/joinMaterial/${id}`);
}

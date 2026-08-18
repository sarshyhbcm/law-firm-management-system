import http from '@/http/index.ts'
import {type SealUseLog} from "@/api/sealUseLog/SealUseLog.ts";

export const getSealListApi = (params: any) => {
    return http.get('/api/sealUseLog/getList', params);
}

export const addSealApi = (data: SealUseLog) => {
    return http.post('/api/sealUseLog', data);
}

export const editSealApi = (data: SealUseLog) => {
    return http.put('/api/sealUseLog', data);
}

export const deleteSealApi = (id: string | number) => {
    return http.delete(`/api/sealUseLog/${id}`);
}

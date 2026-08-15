import http from '@/http/index.ts'

// 上传文件（照片、简历通用），返回访问地址
export const uploadImageApi = (file: File) => {
    const formData = new FormData();
    formData.append('file', file);
    return http.upload('/api/upload/uploadImage', formData);
}

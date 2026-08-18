// 入所类别
export const JOIN_TYPES = ["专职", "兼职", "实习"];

// 证件材料类别（对应《入所流程.docx》办公室留存材料）
export const MATERIAL_TYPES = ["身份证", "毕业证", "学位证", "法律资格证书", "申请实习材料", "正式执业材料", "照片", "简历", "实习生承诺书"];

// 入所状态：1待确认 2通过 3驳回
export const JOIN_STATUS: Record<number, string> = {
    1: "待确认",
    2: "通过",
    3: "驳回",
};

// 合同/案件类型（固定8种，与需求文档一致）
export const CONTRACT_TYPES = ["民事", "刑事", "行政", "仲裁", "法律顾问", "专项法律服务", "法援", "刑事附带民事"];

// 合同状态：1在用 2已变更 3已解除 4已收回
export const CONTRACT_STATUS: Record<number, string> = {
    1: "在用",
    2: "已变更",
    3: "已解除",
    4: "已收回",
};

// 收费类型：1开票 2收据
export const FEE_TYPES: Record<number, string> = {
    1: "开票",
    2: "收据",
};

// 变更类型：1追加 2退还
export const CHANGE_TYPES: Record<number, string> = {
    1: "追加律师费",
    2: "退还律师费",
};

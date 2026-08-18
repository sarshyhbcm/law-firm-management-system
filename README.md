# 东奥律师事务所管理系统

基于 Spring Boot 3 + Vue 3 的律师事务所综合管理系统，覆盖律师档案、委托代理合同、财务管理、入所审批、用章管理等核心业务，包含 RBAC 权限体系与可视化统计报表。

## 项目截图

| 登录页（3D 粒子背景） | 首页驾驶舱 |
|---|---|
| ![登录页](docs/images/login.png) | ![首页驾驶舱](docs/images/dashboard.png) |

| 律师档案列表 | 合同详情 |
|---|---|
| ![律师档案](docs/images/lawyer.png) | ![合同详情](docs/images/contract.png) |

## 技术栈

| 端 | 技术 |
|---|---|
| 后端 | Java 17、Spring Boot 3.2、Spring Security + JWT、MyBatis-Plus、MySQL 8、Druid、Apache POI、Knife4j |
| 前端 | Vue 3、TypeScript、Vite、Element Plus、ECharts、Pinia、Vue Router |
| 其他 | 逻辑外键设计、RBAC 动态菜单权限、Excel 动态表头导入、Canvas 3D 粒子特效 |

## 功能模块

- **系统管理**：用户、角色、菜单管理，角色分配菜单权限（RBAC）
- **律师档案**：基础档案全字段维护、照片/简历上传、证书资质、学术成果、法律顾问单位、社会职务
- **转所审批**：转所申请提交、审批表模板下载、PDF 上传、主任审核（待审 → 通过/驳回）
- **委托代理合同**：合同领用（可转正式合同/补领）、收费登记（开票/收据双口径）、合同变更/解除/收回、金额自动联动、统计报表（ECharts）
- **财务管理**：税务系统发票 Excel 动态表头导入（年度列映射配置）、导入记录留存、发票关联合同归档
- **入所审批**：入所申请、九类证件分类上传、主任确认
- **用章管理**：印章使用登记
- **首页驾驶舱**：关键指标、业务分布图表、待办事项一键跳转

## 快速开始

### 环境要求

- JDK 17
- MySQL 8.0
- Maven 3.6+
- Node.js 18+

### 1. 初始化数据库

```bash
mysql -uroot -p < database/ychs-base-表.sql
```

> 包含全部 24 张表结构及示例数据，库名为 `ychs-base`。

### 2. 启动后端

修改 `sys-springboot/base-web/src/main/resources/application.yml` 中的数据库账号密码，然后：

```bash
cd sys-springboot
mvn -pl base-web spring-boot:run
```

后端默认端口 `8089`。

### 3. 启动前端

```bash
cd sys-practice
npm install
npm run dev
```

前端默认端口 `8081`，已配置代理转发到后端。

### 默认账号

- 账号：`admin`
- 密码：`123456`（以数据库导入数据为准）

## 上传文件说明

上传文件默认保存到 `D:/upload`（可在 `application.yml` 的 `file.upload-dir` 修改），通过 `/images/**` 访问。

## 目录结构

```text
sys
├── sys-springboot        # 后端（base-common / base-web）
│   └── base-web/src/main/java/cn/edu/nuc/web   # 各业务模块
├── sys-practice          # 前端（Vue3 + Vite）
│   └── src/views         # 页面
└── database              # 数据库备份
```

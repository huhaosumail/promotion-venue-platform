# Promotion Venue Platform

电商大促会场搭建平台（独立项目），包含：

- B端搭建：活动管理、分期页面管理、页面搭建、草稿保存、发布
- C端渲染：按渠道与用户命中灰度版本并返回DSL
- 模板体系：系统楼层、共建楼层、灵活画布楼层
- 支持楼层：商品、优惠券、图片热区、Feed流、多Tab、倒计时、富文本等

## 业务架构

### 1. 业务域拆分

- **活动域（Activity）**：定义大促活动的时间窗口、业务线归属。
- **页面域（Stage Page）**：活动下按阶段维护页面（如预热期、爆发期）。
- **版本域（Page Version）**：每次保存草稿形成新版本，支持提审、发布、回滚。
- **灰度域（Gray Rule）**：按渠道、最低版本、流量百分比分流到不同版本。
- **模板域（Floor Template）**：内置系统楼层模板，供 DSL 楼层编排复用。
- **实验域（A/B Metrics）**：自动曝光埋点 + 点击/转化上报 + 版本维度报表。

### 2. 核心业务流程

1. 运营创建活动和分期页面。  
2. 搭建同学编辑页面 DSL 并保存为草稿版本。  
3. 系统执行楼层 schema 校验（`schemaVersion`、`floors[]`、`floorId/type/config`）。  
4. 提交发布审批，版本状态由 `DRAFT` 进入 `APPROVAL_PENDING`。  
5. 审批通过后切换线上版本为 `PUBLISHED`；被替换版本标记为 `ROLLED_BACK`。  
6. 线上渲染按灰度规则命中版本并返回 DSL，同时自动记录 `IMPRESSION`。  
7. 客户端补充上报 `CLICK` / `CONVERSION`，报表按版本聚合计算 CTR/转化率。  

### 3. 发布审批与回滚模型

- **发布**：`/publish` 提交审批，`/publish/{approvalId}/decision` 审批决策。
- **回滚**：`/rollback` 提交回滚审批，审批通过后切回目标历史版本。
- **审批单状态**：`PENDING` / `APPROVED` / `REJECTED`。
- **版本状态**：`DRAFT` / `APPROVAL_PENDING` / `PUBLISHED` / `ROLLED_BACK`。

## 技术架构

### 1. 分层设计

- **Controller 层**（接口编排）
  - `AdminActivityController`
  - `AdminPageController`
  - `AdminReportController`
  - `RenderPageController`
- **Service 层**（业务编排）
  - `VenueStudioService`：活动、页面、版本、审批、灰度、渲染、AB 统计统一编排
  - `PageDslValidator`：页面 DSL 协议校验器
- **DAO 层**（持久化访问）
  - `ActivityDao`
  - `StagePageDao`
  - `PageVersionDao`
  - `GrayRuleDao`
  - `FloorTemplateDao`
  - `PublishApprovalDao`
  - `AbMetricDao`
  - `JsonCodec`（JSON 字段序列化/反序列化）
- **存储层**
  - MySQL（事务型业务数据 + 指标日聚合）

### 2. 持久化表结构（MySQL）

- `activity`：活动主数据
- `stage_page`：分期页面与当前发布版本
- `page_version`：页面版本（含 `page_dsl_json`）
- `gray_rule`：灰度规则（含 `channels_json`）
- `floor_template`：模板元数据与默认配置
- `publish_approval`：发布/回滚审批单
- `ab_metric_daily`：AB 指标日聚合（曝光/点击/转化）

初始化脚本位置：`src/main/resources/schema.sql`。

### 3. 配置与运行时

- 框架：Spring Boot 2.7
- 数据访问：Spring JDBC + `JdbcTemplate`
- 数据源：MySQL 8 驱动 `com.mysql:mysql-connector-j`
- 启动配置：`src/main/resources/application.yml`
  - `MYSQL_URL`
  - `MYSQL_USERNAME`
  - `MYSQL_PASSWORD`
- SQL 初始化：`spring.sql.init.mode=always`

## Quick Start

```bash
cd /Users/edy/Downloads/workspace/promotion-venue-platform
MYSQL_URL='jdbc:mysql://127.0.0.1:3306/promotion_venue?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai' \
MYSQL_USERNAME='root' \
MYSQL_PASSWORD='' \
mvn spring-boot:run
```

服务默认端口 `8090`。

## 本地实跑：搭建到渲染全链路

本仓库已完成一轮**真实本地联调**（MySQL + 后端 + B端 + H5）并产出结果与截图。

### 1) 本地环境与服务启动

1. 启动 MySQL（本机 `127.0.0.1:3306`）并创建库：
   ```sql
   CREATE DATABASE IF NOT EXISTS promotion_venue DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
2. 启动后端（连接本地 MySQL）：
   ```bash
   MYSQL_URL='jdbc:mysql://127.0.0.1:3306/promotion_venue?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai' \
   MYSQL_USERNAME='root' \
   MYSQL_PASSWORD='' \
   mvn spring-boot:run
   ```
3. 启动 B端控制台：
   ```bash
   cd frontend && npm run dev -- --host 0.0.0.0
   ```
4. 启动 H5 渲染端：
   ```bash
   cd h5-client && npm run dev -- --host 0.0.0.0
   ```

### 2) 手动搭建链路（已实测）

1. `POST /admin/activities` 创建活动  
2. `POST /admin/pages` 创建分期页面  
3. `POST /admin/pages/{pageId}/draft` 手动保存 DSL 草稿  
4. `POST /admin/pages/{pageId}/publish` 提交审批  
5. `POST /admin/pages/{pageId}/publish/{approvalId}/decision` 审批通过  

对应响应样例见：

- `docs/e2e/01_activity.json`
- `docs/e2e/02_page.json`
- `docs/e2e/03_manual_draft.json`
- `docs/e2e/06_publish_submit.json`
- `docs/e2e/07_publish_decision.json`

### 3) 智能搭建链路（已实测）

1. `POST /admin/pages/{pageId}/ai-build` 根据提示词自动生成 DSL 并保存草稿  
2. `POST /admin/pages/{pageId}/ai-build/floor-tune` 对 `coupon_boost` 楼层做局部 patch 微调  
3. `POST /admin/pages/{pageId}/gray-rules` 配置 100% 灰度命中（ios/android）  

对应响应样例见：

- `docs/e2e/04_smart_build.json`
- `docs/e2e/05_floor_tune.json`
- `docs/e2e/08_gray_rule.json`

### 4) C端渲染与埋点报表链路（已实测）

1. `GET /render/pages/{pageId}` 命中发布版本并返回 DSL（自动 IMPRESSION）  
2. `POST /render/pages/{pageId}/events` 上报 `CLICK` 与 `CONVERSION`  
3. `GET /admin/reports/ab` 查询版本级指标报表  

对应响应样例见：

- `docs/e2e/09_render.json`
- `docs/e2e/10_click.json`
- `docs/e2e/11_conversion.json`
- `docs/e2e/12_report.json`

### 5) 实跑ID（本次联调用例）

- `ACT_ID=ACT1001137`
- `PAGE_ID=PAGE2001648`
- `MANUAL_VER=VER3001236`
- `SMART_VER=VER3002944`
- `TUNE_VER=VER300390`
- `APV_ID=APV5001911`

源文件：`docs/e2e/ids.env`

### 6) 效果截图

#### B端搭建平台

![B端搭建平台首页](docs/e2e/b_console_home.png)

#### H5渲染页（iPhone 13 视口）

![H5渲染结果](docs/e2e/h5_render.png)

![H5点击埋点后](docs/e2e/h5_event.png)

## 前端 B 端搭建平台（React）

项目新增 `frontend/`，提供一个运营控制台，包含：

- 手动搭建入口：创建活动、创建页面、保存草稿
- 智能搭建入口：`ai-build` 按提示词自动生成页面
- 楼层微调入口：`floor-tune` 按 `floorId` 局部调整并生成新草稿
- 发布审批入口：提审与审批决策
- AB 报表入口：查询版本级指标
- 登录态持久化：用户名和角色写入 `localStorage`
- 可视化 DSL 编辑器：按楼层增删改、上下移动，并支持源码/可视化双向同步
- 智能推荐可解释：为每个楼层展示推荐理由，支持拖拽排序后保存草稿
- 基础权限模型：运营/审核人/管理员三角色，控制搭建、审批、报表操作范围

启动方式：

```bash
cd /Users/edy/Downloads/workspace/promotion-venue-platform/frontend
npm install
npm run dev
```

默认访问 `http://localhost:5173`，默认调用后端 `http://localhost:8090`。

## C 端渲染 H5 项目

项目新增 `h5-client/`，用于模拟 C 端页面渲染与埋点上报，适配 iOS/Android WebView：

- 调用 `GET /render/pages/{pageId}` 拉取版本命中后的 DSL
- 自动识别设备渠道（iOS/Android），支持手工切换 `channel`
- 展示楼层渲染结果（按 floor 卡片展示配置）
- 支持 `CLICK` / `CONVERSION` 事件上报（`POST /render/pages/{pageId}/events`）
- 使用 `viewport-fit=cover` + `safe-area-inset-*` 适配刘海屏与底部安全区

启动方式：

```bash
cd /Users/edy/Downloads/workspace/promotion-venue-platform/h5-client
npm install
npm run dev
```

默认访问 `http://localhost:5174`，默认调用后端 `http://localhost:8090`。

## B端/H5 一致性改造说明

针对“搭建效果与渲染效果不一致”问题，已完成整体重构：

- **统一楼层协议**：`schemaVersion=2.0.0`，并补充 `pageMeta`（标题、主题色）
- **统一渲染组件**：B端预览与 H5 使用同一套楼层渲染规则（视觉一致）
- **重构楼层模型**：主视觉、分类Tab、优惠券、商品网格四类核心楼层
- **B端改为可视化搭建台**：左侧配置，右侧手机实时预览（所见即所得）
- **智能搭建输出升级**：后端智能/兜底 DSL 直接输出与前端渲染一致的结构
- **楼层装修参数面板**：每个楼层支持 `背景色/文字色/内边距/圆角/背景图URL`
- **拖拽画布区**：支持楼层拖拽排序、块级复制、显隐切换、预览模式切换
- **运营化配置升级**：
  - 券楼层支持 `label/threshold/discount/startTime/endTime/desc`，并提供日期选择器
  - 商品楼层支持 `skuId/name/imageUrl/jumpUrl/tag/price`，支持 CSV/JSON 批量导入
  - 保存前执行金额、时间、图片 URL 合法性校验

### 业务视角流程（最新）

1. 运营在 B 端创建活动与页面，进入拖拽画布编辑楼层。  
2. 按楼层类型配置专属业务参数（券规则、商品信息、Tab结构），同步装修参数。  
3. 左侧搭建数据实时驱动右侧手机预览，确保所见即所得。  
4. 保存草稿后可走智能生成、局部微调、审批发布与灰度。  
5. C 端 H5 使用同构组件渲染同一 DSL，埋点与报表链路闭环。  

主要改造文件：

- `frontend/src/venueRenderer.jsx`
- `frontend/src/App.jsx`
- `frontend/src/styles.css`
- `h5-client/src/venueRenderer.jsx`
- `h5-client/src/App.jsx`
- `h5-client/src/styles.css`
- `src/main/java/com/voghion/promo/service/VenueStudioService.java`

## 回归测试与截图（2026-06-16）

已完成“手动搭建 + 智能搭建 + 微调 + 发布 + H5渲染 + 埋点报表”全链路回归。

### 回归产物

- 活动与页面：`docs/e2e/reg_activity.json`、`docs/e2e/reg_page.json`
- 手动草稿：`docs/e2e/reg_manual_draft.json`
- 智能草稿：`docs/e2e/reg_smart_build.json`
- 微调草稿：`docs/e2e/reg_floor_tune.json`
- 发布审批：`docs/e2e/reg_publish_submit.json`、`docs/e2e/reg_publish_decision.json`
- 灰度规则：`docs/e2e/reg_gray_rule.json`
- H5渲染：`docs/e2e/reg_render.json`
- 埋点/报表：`docs/e2e/reg_click.json`、`docs/e2e/reg_conversion.json`、`docs/e2e/reg_report.json`
- 回归ID：`docs/e2e/reg_ids.env`

### 本次回归ID

- `ACT_ID=ACT1001143`
- `PAGE_ID=PAGE2001598`
- `MANUAL_VER=VER3001632`
- `SMART_VER=VER3002656`
- `TUNE_VER=VER3003671`
- `APV_ID=APV5001465`

### 最新效果图

#### B端搭建画布（拖拽 + 专属配置）

![B端搭建平台首页](docs/e2e/b_console_home.png)

#### H5渲染（商品/券生产化字段已渲染）

![H5渲染结果](docs/e2e/h5_render.png)

![H5点击埋点后](docs/e2e/h5_event.png)

## 关键接口

- `POST /admin/activities` 创建活动
- `POST /admin/pages` 创建分期页面
- `POST /admin/pages/{pageId}/draft` 保存页面草稿（带楼层 DSL 校验）
- `POST /admin/pages/{pageId}/ai-build` 智能搭建（LangGraph4j + 原生Agent，支持按提示词自动生成）
- `POST /admin/pages/{pageId}/ai-build/floor-tune` 按楼层微调并自动保存新草稿
- `POST /admin/pages/{pageId}/publish` 提交发布审批
- `POST /admin/pages/{pageId}/publish/{approvalId}/decision` 审批发布/驳回
- `POST /admin/pages/{pageId}/rollback` 提交回滚审批
- `POST /admin/pages/{pageId}/gray-rules` 配置灰度规则
- `GET /admin/templates` 查询模板库
- `GET /render/pages/{pageId}` C端渲染（带灰度命中 + IMPRESSION自动埋点）
- `POST /render/pages/{pageId}/events` 上报 CLICK/CONVERSION 埋点
- `GET /admin/reports/ab` 获取 A/B 指标报表

## 典型联调链路

1. 创建活动：`POST /admin/activities`  
2. 创建页面：`POST /admin/pages`  
3. 保存草稿：`POST /admin/pages/{pageId}/draft`  
4. 提交发布审批：`POST /admin/pages/{pageId}/publish`  
5. 审批通过：`POST /admin/pages/{pageId}/publish/{approvalId}/decision`  
6. 渲染命中版本：`GET /render/pages/{pageId}`  
7. 上报点击/转化：`POST /render/pages/{pageId}/events`  
8. 查询AB报表：`GET /admin/reports/ab`  

## 智能搭建（LangGraph4j + 原生Agent）

### 能力目标

- 运营输入提示词（活动诉求、品类、主题、节日、目标转化率）
- 系统自动生成可发布的页面 DSL（遵循楼层 schema）
- 支持在单楼层粒度做二次微调并落为新草稿版本

### 工作流设计

LangGraph4j 编排图（`START -> parseIntent -> planFloors -> buildDsl -> qualityGate -> END`）：

1. `parseIntent`：原生 Agent 从提示词提取结构化意图（品类/主题/节日/人群/目标转化率）
2. `planFloors`：结合模板库规划楼层组合
3. `buildDsl`：生成 `schemaVersion + floors[] + meta` DSL
4. `qualityGate`：进入业务 DSL 校验后再落草稿

### 原生 Agent

- `NativeVenueBuildAgent` 为内置 Agent（无外部依赖），负责：
  - 意图解析（含兜底推断）
  - 楼层规划（高转化目标自动增强券/倒计时等转化组件）
  - DSL 组装与摘要输出
- 返回 `workflowTrace` 便于运营理解“为什么生成这样”

### 智能搭建接口示例

```bash
curl -s -X POST "http://localhost:8090/admin/pages/PAGE2001/ai-build" \
  -H "Content-Type: application/json" \
  -d '{
    "operator":"alice",
    "prompt":"我要做父亲节男装活动，强调品质礼赠，目标转化率0.12",
    "category":"男装",
    "theme":"父亲节礼赠",
    "festival":"父亲节",
    "targetConversionRate":0.12,
    "saveAsDraft":true
  }'
```

### 楼层微调接口示例

```bash
curl -s -X POST "http://localhost:8090/admin/pages/PAGE2001/ai-build/floor-tune" \
  -H "Content-Type: application/json" \
  -d '{
    "operator":"alice",
    "sourceVersionId":"VER3001",
    "floorId":"coupon_boost",
    "floorTitle":"父亲节加码券",
    "configPatch":{"couponIntensity":"max","threshold":"199-30"}
  }'
```

## 后续可扩展方向

- 审批流扩展为多级审批（运营负责人/技术值班/风控）
- DSL 校验升级为按楼层类型的细粒度 JSON Schema
- A/B 报表增加渠道、国家、端能力维度下钻
- 引入 Flyway/Liquibase 管理数据库变更版本

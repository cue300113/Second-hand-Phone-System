## 修改概述

本次 PR 针对二手手机回收系统进行了五个方面的功能增强与体验优化：

### 1. 联系方式 11 位数字校验（前后端双重保障）
- **前端**：手机号输入框限制 `maxlength=11`，正则 `/^\d{11}$/` 实时校验，输入非 11 位数字即刻红色提示
- **后端**：`CreateOrderRequest.contact` 字段增加 `@Pattern(regexp = "\\d{11}", message = "联系方式必须为11位数字")` 注解，防止绕过前端直接调接口注入非法数据
- **数据模型扩展**：`CreateOrderRequest` 和 `RecycleOrder` 新增 `latitude` / `longitude` 字段（Double），为后续定位功能做准备

### 2. 回收地址定位服务（GPS + 高德逆地理编码）
- 浏览器调用 `navigator.geolocation.getCurrentPosition()` 获取用户 GPS 坐标
- 后端新增 `LocationController`，代理调用**高德地图逆地理编码 API**（免费额度 30 万次/天），将经纬度解析为"省份 + 城市"中文名称
- 定位成功显示「✅ 已定位到：广东省 广州市」；定位失败自动展示手动输入框
- 下单地址格式：`省份 城市 详细地址`

### 3. AI 智能咨询（Spring AI 集成 DeepSeek）
- 引入 `spring-ai-openai-spring-boot-starter`（1.0.0-M4），利用 DeepSeek 的 OpenAI 兼容接口
- 新增 `AIChatController`，系统提示词设定 AI 角色为回收顾问「小回」
- 前端新增紫色主题聊天卡片：气泡对话、打字跳动动画、4 个推荐问题一键发送、多轮对话自动携带最近 10 轮历史

### 4. UI 全面美化
- 绿色环保主色调（`#10b981`），统一的圆角/阴影/渐变设计系统
- 表单字段带 emoji 图标标签，输入框 focus 绿色发光边框
- 状态标签四色区分（待确认-黄、已预约-蓝、已完成-绿、已取消-灰）
- 响应式布局，移动端自动切换单列；订单为空时显示空状态引导

### 5. 安全性：API Key 脱敏
- `application.properties` 中所有 Key 改为 `${DEEPSEEK_API_KEY:}` / `${AMAP_API_KEY:}` 环境变量占位符
- 真实 Key 存放在 `application-local.properties`（已加入 `.gitignore`），不会被提交到 GitHub
- 新增 `backend/.gitignore`，同时排除 `target/`、`.env`、`secrets/` 等敏感目录

---

## AI 协作记录 (Model Feedback)

以下记录本次开发过程中 AI 模型首次生成方案的不足，以及通过 Prompt 引导修正的过程：

### 问题 1：逆地理编码 API 选型不当——脱离国内网络环境
**现象**：模型首选的 Nominatim（OpenStreetMap）和 Photon（komoot.io）均为海外服务。前端 `fetch` 直连被 GFW 阻断，改为后端 `RestTemplate` 代理调用后仍然不可达，持续返回「未能解析省市名称」。
**修正**：经过 3 轮反馈（前端直连失败 → 后端代理失败 → 确认 GFW 问题），最终切换到**高德地图 Web 服务 API**（`restapi.amap.com`）。高德在国内可用，免费额度充足，逆地理编码字段（`province`/`city`）为中文，无需额外处理。

### 问题 2：城市选择器代码臃肿——过度工程化
**现象**：逆地理编码失败后，模型生成了约 50 行中国省份/城市静态数据 + 省份-城市二级联动下拉框组件，代码体积庞大且维护成本高。
**修正**：用户 Prompt「不需要所有城市都写在代码里太臃肿了，定位不到就让用户手动填写」，模型随即删除全部静态城市数据，改为一个 `<input>` 文本框（placeholder: "例如：广东省广州市"），简洁且灵活。

### 问题 3：API Key 硬编码在配置文件——安全风险
**现象**：模型将 DeepSeek API Key 和高德 API Key 直接写入 `application.properties`。用户计划上传 GitHub，存在密钥泄露风险。
**修正**：用户 Prompt「不要让 apikey 保存在 application.properties 中，因为我要传到 GitHub 上」。模型改为：
- `application.properties` 仅保留 `${VAR_NAME:}` 占位符（安全可提交）
- 新增 `application-local.properties` 存储真实 Key，加入 `.gitignore`
- 说明通过 `spring.profiles.active=local` 自动加载本地配置

### 问题 4：Spring 占位符语法引起启动崩溃
**现象**：用户将高德 Key 填入 `amap.api-key=${4e0fa5fb...}`——即 Key 外面套了 `${}` 符号。Spring 将其视为变量占位符尝试解析，由于 Key 值本身就是随机字符串，解析失败导致 `BeanCreationException`。
**修正**：模型解释 `${...}` 是 Spring Property Placeholder 语法而非配置值格式，纯字符串 Key 直接写即可。同时将应用改为环境变量方案，从根本上避免了 `application.properties` 中出现任何 Key 值。

### 问题 5：RestTemplate 缺少 User-Agent 请求头
**现象**：早期版本 `LocationController` 使用裸 `RestTemplate.getForObject()` 调用 Nominatim API，返回 HTTP 403。Nominatim 强制要求请求携带 `User-Agent` 头。
**修正**：改为 `RestTemplate.exchange()` 方法，通过 `HttpHeaders` 显式设置 `User-Agent: PhoneRecycleApp/1.0`。虽然最终切到高德 API（不需要 User-Agent 约束），但该经验已沉淀至代码注释中供后续参考。

### 问题 6：前端直连第三方 API 架构不当
**现象**：模型最初在浏览器端通过 `fetch()` 直连 Nominatim API。在 GFW 环境下失败后，仍尝试在浏览器端修补（加 User-Agent、换 URL）。
**修正**：用户反馈定位始终失败后，模型重新评估架构，将逆地理编码调用移至后端 `LocationController`，前端改为调用自己的后端接口 `/api/location/reverse`。这是正确的分层架构——第三方 API 调用应由服务端完成，前端不应直连非自有服务。
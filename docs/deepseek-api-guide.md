# DeepSeek AI 咨询功能 — 接入配置指南

> 本文档指导你如何配置 DeepSeek API Key 以启用 AI 智能咨询功能。

---

## 一、概述

本系统使用 **Spring AI** 框架集成 **DeepSeek** 大模型，为用户提供二手手机回收相关的智能咨询服务。

AI 角色设定：名字叫"小回"，专业二手手机回收顾问，负责解答估价、流程、数据安全、电池健康等问题。

---

## 二、获取 DeepSeek API Key

### 步骤：

1. 打开 [DeepSeek 开放平台](https://platform.deepseek.com/)
2. 注册 / 登录账号
3. 进入 [API Keys 页面](https://platform.deepseek.com/api_keys)
4. 点击 **「创建 API Key」**
5. 复制生成的密钥（形如 `sk-xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx`）

> ⚠️ **注意**：API Key 只会在创建时显示一次，请妥善保存。

### 计费说明：

| 模型 | 价格 |
|------|------|
| `deepseek-chat` | ￥1 / 百万 tokens（输入），￥2 / 百万 tokens（输出） |

新用户通常赠送免费额度，足够开发测试使用。

---

## 三、配置 API Key

### 方式一：环境变量（推荐）

在系统环境变量或启动脚本中设置：

**Windows (PowerShell):**
```powershell
$env:DEEPSEEK_API_KEY = "sk-your-api-key-here"
```

**Windows (CMD):**
```cmd
set DEEPSEEK_API_KEY=sk-your-api-key-here
```

**Linux / macOS:**
```bash
export DEEPSEEK_API_KEY=sk-your-api-key-here
```

### 方式二：直接修改配置文件

编辑文件：[application.properties](../backend/src/main/resources/application.properties)

找到这一行，替换为你的 API Key：
```properties
spring.ai.openai.api-key=${DEEPSEEK_API_KEY:your-deepseek-api-key-here}
```

改为：
```properties
spring.ai.openai.api-key=sk-xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
```

> ⚠️ **不要将 API Key 提交到 Git！** 建议使用环境变量方式。

---

## 四、DeepSeek 配置详情

配置位于 [application.properties](../backend/src/main/resources/application.properties)：

```properties
# API 密钥（支持环境变量占位符）
spring.ai.openai.api-key=${DEEPSEEK_API_KEY:your-deepseek-api-key-here}

# DeepSeek API 地址（OpenAI 兼容接口）
spring.ai.openai.base-url=https://api.deepseek.com

# 模型选择
spring.ai.openai.chat.options.model=deepseek-chat

# 温度（0-1，越高越有创意，越低越严谨）
spring.ai.openai.chat.options.temperature=0.7

# 最大输出 token 数
spring.ai.openai.chat.options.max-tokens=2000
```

| 配置项 | 说明 | 可选值 |
|--------|------|--------|
| `model` | 模型名称 | `deepseek-chat`（默认）、`deepseek-reasoner`（推理增强） |
| `temperature` | 创造性 | `0.0`（严谨） ~ `1.5`（创意） |
| `max-tokens` | 最大输出长度 | 1 ~ 8192 |

---

## 五、接口文档

### 5.1 发送咨询消息

**接口路径：** `POST /api/ai/chat`

**Content-Type:** `application/json`

#### 请求体

```json
{
  "message": "我的 iPhone 13 用了两年，屏幕完好，大概能卖多少钱？",
  "history": [
    {
      "role": "user",
      "content": "你好"
    },
    {
      "role": "assistant",
      "content": "你好！我是小回，有什么可以帮你的？"
    }
  ]
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `message` | String | **是** | 用户当前消息 |
| `history` | Array | 否 | 对话历史，用于多轮对话上下文 |
| `history[].role` | String | 是 | `user` 或 `assistant` |
| `history[].content` | String | 是 | 消息内容 |

#### 成功响应 (200)

```json
{
  "reply": "根据市场行情，iPhone 13 使用两年、屏幕完好的情况..."
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| `reply` | String | AI 回复内容 |

#### 错误响应

| HTTP 状态码 | 说明 |
|-------------|------|
| `400` | 请求参数校验失败（message 为空） |
| `503` | AI 服务调用失败（API Key 无效 / 网络异常 / 余额不足） |

---

## 六、前端聊天功能

### 功能特性

- **欢迎引导**：首次进入显示推荐问题气泡，点击即可发送
- **多轮对话**：自动携带最近 10 轮对话历史作为上下文
- **打字动画**：等待 AI 回复时显示跳动圆点动画
- **自动滚动**：新消息自动滚动到底部
- **紫色主题**：AI 聊天区使用紫色系配色，与主回收功能区分

### 推荐问题

| 问题 | 类别 |
|------|------|
| 我的 iPhone 13 用了两年，屏幕完好，大概能卖多少钱？ | 估价咨询 |
| 回收手机的流程是什么样的？需要注意什么？ | 回收流程 |
| 卖手机前如何彻底清除个人数据？ | 数据安全 |
| 手机电池健康度多少就该换了？ | 电池建议 |

---

## 七、AI 系统提示词

当前 AI 角色设定（System Prompt）：

```
你是一个专业的二手手机回收顾问，名字叫"小回"。
你的职责是：
1. 为用户解答二手手机回收相关的问题（估价、流程、注意事项等）
2. 提供手机型号推荐、市场价格参考
3. 介绍回收流程、环保知识
4. 帮助用户判断手机成色、评估电池健康度
5. 回答关于数据清除、隐私保护的问题

要求：
- 回答简洁友好，使用中文
- 如果不确定的问题，诚实告知
- 遇到与手机回收无关的问题，礼貌引导回到回收话题
- 回答控制在 300 字以内
```

如需修改 AI 行为，编辑 [AIChatController.java](../backend/src/main/java/com/example/recycle/controller/AIChatController.java) 中的 `SYSTEM_PROMPT` 常量。

---

## 八、项目结构

```
backend/
├── pom.xml                          # 依赖：spring-ai-openai-spring-boot-starter
├── src/main/resources/
│   └── application.properties       # DeepSeek API 配置
└── src/main/java/com/example/recycle/
    ├── controller/
    │   └── AIChatController.java    # AI 聊天接口
    └── model/
        └── ChatRequest.java         # 聊天请求 DTO

frontend/
└── src/
    ├── App.vue                      # AI 聊天 UI（卡片3）
    └── style.css                    # 聊天界面样式

docs/
└── deepseek-api-guide.md           # 本文档
```

---

## 九、常见问题

**Q: 启动后端报 "程序包org.springframework.ai不存在"？**
A: 首次需要下载 Spring AI 依赖，执行 `mvn clean compile`。确保网络可访问 `https://repo.spring.io/milestone`。

**Q: 发送消息提示 "AI 服务调用失败"？**
A: 检查：
1. API Key 是否正确填写
2. DeepSeek 账户是否有余额
3. 网络是否能访问 `https://api.deepseek.com`

**Q: 如何更换模型？**
A: 修改 `application.properties` 中的 `spring.ai.openai.chat.options.model` 值，例如 `deepseek-reasoner`。

**Q: 对话历史占用太多 token？**
A: 前端已限制最多携带 20 条历史消息（10 轮对话），可在 App.vue 的 `sendMessage()` 函数中调整 `.slice(-20)` 的值。
# AI智能数据摘要功能 - API文档

## 一、功能概述

AI智能数据摘要功能为荷叶管理系统提供自动化数据洞察能力，通过调用AI大模型（如通义千问、文心一言、ChatGPT）对用户数据、订单数据、商户数据进行分析，生成专业的运营摘要报告。

## 二、技术架构

```
┌─────────────────────────────────────────────────────────────────┐
│                     前端展示层                                  │
│   ┌─────────────────────────────────────────────────────────┐   │
│   │              AiSummaryCard.vue                         │   │
│   │   - 用户管理页面 / 订单管理页面 / 商户管理页面           │   │
│   └─────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                     Controller层                               │
│   ┌─────────────────────────────────────────────────────────┐   │
│   │              AiSummaryController.java                   │   │
│   │   - GET /ai/summary/{dataType}                         │   │
│   └─────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                     Service层                                  │
│   ┌─────────────────────────────────────────────────────────┐   │
│   │              AiSummaryServiceImpl.java                  │   │
│   │   - 缓存查询 → 数据统计 → Prompt生成 → AI调用 → 缓存    │   │
│   └─────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                     数据层 & AI服务                            │
│   ┌──────────────┐  ┌──────────────┐  ┌──────────────┐        │
│   │  SysUserMapper│  │VoucherOrderMapper│  │  ShopMapper│        │
│   │  (用户统计)   │  │  (订单统计)    │  │ (商户统计)   │        │
│   └──────────────┘  └──────────────┘  └──────────────┘        │
│                              │                                 │
│                              ▼                                 │
│   ┌──────────────────────────────────────────────────────┐     │
│   │                  AI大模型服务                         │     │
│   │   通义千问 / 文心一言 / ChatGPT                      │     │
│   └──────────────────────────────────────────────────────┘     │
└─────────────────────────────────────────────────────────────────┘
```

## 三、接口说明

### 3.1 获取数据摘要

| 属性 | 值 |
|------|-----|
| **请求方式** | GET |
| **接口路径** | `/ai/summary/{dataType}` |
| **所属文件** | `AiSummaryController.java` |

#### 路径参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| dataType | String | 是 | 数据类型：`user`(用户数据) / `order`(订单数据) / `shop`(商户数据) |

#### 查询参数

| 参数名 | 类型 | 必填 | 默认值 | 说明 |
|--------|------|------|--------|------|
| timeRange | String | 否 | 7d | 时间范围：`7d`(7天) / `30d`(30天) / `90d`(90天) |

#### 成功响应

```json
{
  "code": 200,
  "msg": "success",
  "data": "本周新增用户1,234人，环比增长15%，增长势头良好。建议加大周末推广力度，进一步提升新用户转化。"
}
```

#### 失败响应

```json
{
  "code": 400,
  "msg": "不支持的数据类型: xxx"
}
```

#### 调用示例

**cURL**
```bash
# 获取用户数据摘要（最近7天）
curl -X GET "http://localhost:8080/ai/summary/user?timeRange=7d"

# 获取订单数据摘要（最近30天）
curl -X GET "http://localhost:8080/ai/summary/order?timeRange=30d"

# 获取商户数据摘要（最近90天）
curl -X GET "http://localhost:8080/ai/summary/shop?timeRange=90d"
```

**JavaScript**
```javascript
import { getAiSummary } from '@/api/ai/summary'

// 获取用户数据摘要
const userSummary = await getAiSummary('user', '7d')

// 获取订单数据摘要
const orderSummary = await getAiSummary('order', '30d')

// 获取商户数据摘要
const shopSummary = await getAiSummary('shop', '90d')
```

## 四、数据模型

### 4.1 用户数据统计

| 字段 | 类型 | 说明 |
|------|------|------|
| newUserCount | Long | 新增用户数 |
| activeUserCount | Long | 活跃用户数 |
| growthRate | Double | 环比增长率(%) |
| normalCount | Long | 正常状态用户数 |
| disabledCount | Long | 禁用状态用户数 |

### 4.2 订单数据统计

| 字段 | 类型 | 说明 |
|------|------|------|
| orderCount | Long | 订单总量 |
| conversionRate | Double | 支付转化率(%) |
| totalAmount | Double | 订单总金额 |
| growthRate | Double | 环比增长率(%) |
| peakHour | String | 高峰时段 |

### 4.3 商户数据统计

| 字段 | 类型 | 说明 |
|------|------|------|
| totalShopCount | Long | 商户总数 |
| newShopCount | Long | 新增商户数 |
| growthRate | Double | 环比增长率(%) |
| normalCount | Long | 正常状态商户数 |
| pausedCount | Long | 暂停状态商户数 |
| avgRating | Double | 平均评分 |

## 五、Prompt设计

### 5.1 用户数据Prompt模板

```
你是一位专业的数据分析师，擅长分析商户运营数据。
请根据以下用户注册数据生成一份50-80字的运营摘要：
- 数据类型：用户注册数据
- 时间范围：最近7天
- 统计数据：
  - 新增用户数：{newUserCount}人
  - 环比增长率：{growthRate}%
  - 活跃用户数：{activeUserCount}人
  - 状态分布：正常{normalCount}人，禁用{disabledCount}人

请输出包含：数据概览、趋势分析、异常提示（如有）、具体建议的运营摘要。
```

### 5.2 订单数据Prompt模板

```
你是一位专业的数据分析师，擅长分析商户运营数据。
请根据以下订单数据生成一份50-80字的运营摘要：
- 数据类型：订单数据
- 时间范围：最近7天
- 统计数据：
  - 订单总量：{orderCount}单
  - 支付转化率：{conversionRate}%
  - 订单金额：{totalAmount}元
  - 环比增长率：{growthRate}%
  - 时段分布：高峰时段{peakHour}

请输出包含：数据概览、趋势分析、异常提示（如有）、具体建议的运营摘要。
```

### 5.3 商户数据Prompt模板

```
你是一位专业的数据分析师，擅长分析商户运营数据。
请根据以下商户数据生成一份50-80字的运营摘要：
- 数据类型：商户数据
- 时间范围：最近7天
- 统计数据：
  - 商户总数：{totalShopCount}家
  - 新增商户数：{newShopCount}家
  - 环比增长率：{growthRate}%
  - 状态分布：正常{normalCount}家，暂停{pausedCount}家
  - 平均评分：{avgRating}分

请输出包含：数据概览、趋势分析、异常提示（如有）、具体建议的运营摘要。
```

## 六、配置说明

### 6.1 application.yml 配置

```yaml
# AI配置
ai:
  # AI服务类型：qwen(通义千问)、baidu(文心一言)、openai(ChatGPT)
  service-type: qwen
  # API基础URL（通义千问）
  api-url: https://dashscope.aliyuncs.com/api/text-generation/v1
  # API Key（建议通过环境变量注入）
  api-key: ${AI_API_KEY:your-api-key}
  # 模型名称
  model-name: qwen-turbo
  # 请求超时时间（毫秒）
  timeout: 20000
  # 最大重试次数
  max-retries: 3
  # 缓存过期时间（秒），默认1小时
  cache-expire-seconds: 3600
  # 缓存键前缀
  cache-prefix: ai:summary:
```

### 6.2 AI服务配置说明

| 服务类型 | API URL | 模型名称 |
|----------|---------|----------|
| 通义千问 | https://dashscope.aliyuncs.com/api/text-generation/v1 | qwen-turbo |
| 文心一言 | https://aip.baidubce.com/rpc/2.0/ai_custom/v1/wenxinworkshop/chat/completions | ernie-bot |
| ChatGPT | https://api.openai.com/v1/chat/completions | gpt-3.5-turbo |

## 七、核心类说明

### 7.1 Controller层

| 类名 | 说明 | 文件路径 |
|------|------|----------|
| AiSummaryController | AI摘要接口控制器 | `lotus-admin/src/main/java/com/lotus/web/controller/ai/AiSummaryController.java` |

### 7.2 Service层

| 类名 | 说明 | 文件路径 |
|------|------|----------|
| IAiSummaryService | AI摘要服务接口 | `lotus-system/src/main/java/com/lotus/system/service/IAiSummaryService.java` |
| AiSummaryServiceImpl | AI摘要服务实现 | `lotus-system/src/main/java/com/lotus/system/service/impl/AiSummaryServiceImpl.java` |

### 7.3 工具类

| 类名 | 说明 | 文件路径 |
|------|------|----------|
| AiPromptUtil | Prompt生成工具类 | `lotus-system/src/main/java/com/lotus/system/util/AiPromptUtil.java` |

### 7.4 配置类

| 类名 | 说明 | 文件路径 |
|------|------|----------|
| AiConfig | AI配置类 | `lotus-system/src/main/java/com/lotus/system/config/AiConfig.java` |

### 7.5 前端组件

| 组件名 | 说明 | 文件路径 |
|--------|------|----------|
| AiSummaryCard | AI摘要卡片组件 | `lotus-ui/src/components/AiSummaryCard.vue` |

## 八、缓存策略

### 8.1 缓存键设计

```
ai:summary:{dataType}:{timeRange}
```

示例：
- `ai:summary:user:7d` - 用户数据7天摘要缓存
- `ai:summary:order:30d` - 订单数据30天摘要缓存
- `ai:summary:shop:90d` - 商户数据90天摘要缓存

### 8.2 缓存过期策略

- 默认过期时间：1小时（3600秒）
- 可通过配置 `ai.cache-expire-seconds` 调整

## 九、降级方案

当AI接口调用失败时，系统会返回模拟摘要作为降级方案：

| 数据类型 | 降级摘要 |
|----------|----------|
| user | "最近数据显示用户增长趋势良好，建议继续优化注册流程提升转化率。" |
| order | "订单量保持稳定增长，支付转化率表现良好，建议关注高峰时段服务稳定性。" |
| shop | "商户数量稳步增加，评分表现优异，建议加强商户运营支持提升活跃度。" |

## 十、安全注意事项

1. **API Key安全**：建议通过环境变量注入API Key，不要硬编码在配置文件中
2. **接口权限控制**：建议在SecurityConfig中配置接口权限，只允许管理员访问
3. **输入参数校验**：接口会对输入参数进行校验，防止非法请求
4. **限流控制**：建议配置接口限流，防止AI接口过载

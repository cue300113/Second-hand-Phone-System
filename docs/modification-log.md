# 项目改造文档：联系方式验证 + 定位服务回收地址

> 修改日期：2026-06-08
> 修改范围：前后端

---

## 一、改造概述

本次改造涉及两个核心功能：
1. **联系方式**：限制为 **11位数字** 手机号，前后端双重校验
2. **回收地址**：改为浏览器定位服务 → 逆地理编码显示省市 + 用户手动填写详细地址

---

## 二、后端修改

### 2.1 [CreateOrderRequest.java](../backend/src/main/java/com/example/recycle/model/CreateOrderRequest.java)

**改动内容：**

| 字段 | 修改前 | 修改后 |
|------|--------|--------|
| `contact` | `@NotBlank String` | `@NotBlank @Pattern(regexp = "\\d{11}", message = "联系方式必须为11位数字") String` |
| `address` | `@NotBlank String` (存完整地址) | `@NotBlank String` (存拼接后的完整地址) |
| `latitude` | 无 | `@NotNull Double` (新增) |
| `longitude` | 无 | `@NotNull Double` (新增) |

**关键代码：**
```java
@NotBlank @Pattern(regexp = "\\d{11}", message = "联系方式必须为11位数字") String contact,
@NotNull Double latitude,
@NotNull Double longitude,
```

- `@Pattern` 注解通过正则 `\d{11}` 确保联系方式为纯11位数字
- 新增 `latitude` / `longitude` 字段存储 GPS 坐标

### 2.2 [RecycleOrder.java](../backend/src/main/java/com/example/recycle/model/RecycleOrder.java)

**改动内容：**
- 新增字段：`private Double latitude;` 和 `private Double longitude;`
- 构造函数增加对应参数
- 新增 `getLatitude()` / `getLongitude()` getter 方法

### 2.3 [OrderService.java](../backend/src/main/java/com/example/recycle/service/OrderService.java)

**改动内容：**
- `createOrder()` 方法中，创建 `RecycleOrder` 对象时传入新增的 `latitude` / `longitude` 参数

---

## 三、前端修改

### 3.1 [App.vue](../frontend/src/App.vue)

#### 3.1.1 联系方式改造

**模板改动：**
```html
<!-- 修改前 -->
<input v-model.trim="form.contact" placeholder="手机号" />

<!-- 修改后 -->
<input
  type="tel"
  v-model.trim="form.contact"
  placeholder="请输入11位手机号"
  maxlength="11"
  pattern="\d{11}"
  autocomplete="tel"
/>
<small v-if="form.contact && !/^\d{11}$/.test(form.contact)" style="color: #e74c3c;">
  联系方式必须为11位数字
</small>
```

- `type="tel"`：触发移动端数字键盘
- `maxlength="11"`：限制最多输入11个字符
- `pattern="\d{11}"`：浏览器原生正则校验
- 实时提示：输入非11位数字时显示红色错误提示

**JS 校验改动：**

在 `validateForm()` 中新增：
```js
if (form.contact && !/^\d{11}$/.test(form.contact)) return '联系方式必须为11位数字'
```

在 `createOrder()` 中新增二次校验：
```js
if (!/^\d{11}$/.test(form.contact)) {
  message.value = '联系方式必须为11位数字'
  return
}
```

#### 3.1.2 回收地址改造

**数据模型变化：**

```js
// 修改前
const form = reactive({
  address: ''       // 单字段完整地址
})

// 修改后
const form = reactive({
  latitude: 0,      // 新增：GPS纬度
  longitude: 0,     // 新增：GPS经度
  detailAddress: '' // 新增：用户填写的详细地址
})
```

**新增状态变量：**

| 变量 | 类型 | 说明 |
|------|------|------|
| `locationLoading` | `ref(false)` | 定位进行中状态 |
| `locationError` | `ref('')` | 定位错误信息 |
| `locationSuccess` | `ref(false)` | 定位是否成功 |
| `locationAddress` | `ref('')` | 逆地理编码后的省市名称（如"广东省 广州市"） |

**地址 UI 改动：**

```html
<!-- 修改前：简单文本框 -->
<input v-model.trim="form.address" placeholder="请输入地址" />

<!-- 修改后：定位按钮 + 省市展示 + 详细地址 -->
<button @click="getLocation" :disabled="locationLoading">
  📍 获取当前位置
</button>
<span v-if="locationSuccess && locationAddress">✅ 已定位到：广东省 广州市</span>
<span v-if="locationError">错误提示</span>
<input v-model.trim="form.detailAddress" placeholder="请填写详细地址..." />
```

**`getLocation()` 函数：**

使用浏览器原生 **Geolocation API** 获取坐标，然后调用 **Nominatim 逆地理编码 API** 获取省市名称：

```js
navigator.geolocation.getCurrentPosition(
  async (position) => {
    form.latitude = position.coords.latitude
    form.longitude = position.coords.longitude

    // 调用 Nominatim 逆地理编码 API，将坐标转为省市名称
    const geoUrl = `https://nominatim.openstreetmap.org/reverse?format=json&lat=${lat}&lon=${lon}&accept-language=zh`
    const data = await fetch(geoUrl).then(r => r.json())
    const addr = data.address || {}
    locationAddress.value = [addr.province, addr.city].filter(Boolean).join(' ')
  },
  // ...
)
```

- 定位参数：`enableHighAccuracy: true`（高精度）、`timeout: 10000`（10秒超时）、`maximumAge: 0`（不用缓存）
- 逆地理编码：调用 OpenStreetMap Nominatim 免费 API，无需 API Key
- 字段兼容：依次尝试 `province/state`（省）和 `city/town/county/district`（市/区）
- 容错：逆地理编码失败时提示"未能解析省市名称"，不阻止定位完成

**下单时地址组装：**

```js
// 格式：省份 城市 详细地址（用户看到的是地名，不再是经纬度）
const fullAddress = locationAddress.value
  ? `${locationAddress.value} ${form.detailAddress}`
  : form.detailAddress
```

### 3.2 [style.css](../frontend/src/style.css)

新增样式：
- `.location-section`：定位区域虚线边框卡片
- `.location-row`：定位按钮行 flex 布局
- `.location-btn`：绿色定位按钮样式
- `.error-msg`：错误消息红色加粗
- `input[type="tel"]`：等宽字体 + 字符间距

---

## 四、接口数据结构变化

### POST /api/orders 请求体

```diff
{
  "phoneId": 1,
  "sellerName": "张三",
- "contact": "1381234",
+ "contact": "13812345678",
- "address": "北京市朝阳区XX路XX号",
+ "address": "北京市 北京市 朝阳区XX小区3栋2单元101",
+ "latitude": 39.904200,
+ "longitude": 116.407400,
  "appearance": "good",
  "batteryHealth": 90,
  "screenDamaged": false,
  "canBoot": true
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `contact` | String | 是 | **必须是11位数字**，如 `13812345678` |
| `address` | String | 是 | 完整地址，格式：`省份 城市 详细地址`（如 `广东省 广州市 天河区XX小区3栋101`） |
| `latitude` | Double | 是 | GPS 纬度（新增） |
| `longitude` | Double | 是 | GPS 经度（新增） |

---

## 五、验证规则总结

| 层级 | 字段 | 规则 | 错误提示 |
|------|------|------|----------|
| 前端实时 | `contact` | `/^\d{11}$/` | "联系方式必须为11位数字" |
| 前端下单 | `contact` | `/^\d{11}$/` | "联系方式必须为11位数字" |
| 前端下单 | 定位 | `locationSuccess === true` | "请先点击'获取当前位置'完成定位" |
| 前端下单 | `detailAddress` | 非空 | "请填写姓名、联系方式和详细地址" |
| 后端 | `contact` | `@Pattern(regexp = "\\d{11}")` | "联系方式必须为11位数字" |
| 后端 | `latitude` | `@NotNull` | Spring 默认校验 |
| 后端 | `longitude` | `@NotNull` | Spring 默认校验 |

---

## 六、用户操作流程

```
1. 用户填写手机信息（机型、成色等）
2. 用户输入11位手机号 → 实时校验格式
3. 用户点击"📍 获取当前位置" → 浏览器弹出定位授权
   ├─ 允许 → 获取GPS坐标 → 调用逆地理编码API → 显示"✅ 已定位到：广东省 广州市"
   └─ 拒绝 → 显示错误提示 ❌
4. 用户在"详细地址"中填写具体位置（小区、楼栋、门牌号）
5. 点击"确认下单" → 前端校验通过 → 发送到后端 → 后端校验通过 → 创建订单
```

---

## 七、浏览器兼容性与注意事项

### 定位功能要求：
- 需要 **HTTPS** 环境（或 `localhost`）
- 浏览器需支持 Geolocation API（所有现代浏览器均支持）
- 用户需在浏览器中**授权定位权限**
- 如果用户拒绝授权，需引导用户在浏览器设置中开启

### 逆地理编码服务：
- 使用 **OpenStreetMap Nominatim** 免费 API，无需 API Key
- 请求格式：`https://nominatim.openstreetmap.org/reverse?format=json&lat={lat}&lon={lon}&accept-language=zh`
- 有请求频率限制（1次/秒），适用于低频定位场景
- `accept-language=zh` 参数返回中文省市名称
- 逆地理编码失败不影响定位流程，仅提示"未能解析省市名称"

### 联系方式：
- 仅支持中国大陆11位手机号格式
- 前端的 `maxlength="11"` 会阻止输入超过11个字符
- 后端 `@Pattern` 提供二次保障

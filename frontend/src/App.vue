<template>
  <div class="container">
    <!-- 头部 -->
    <header class="app-header">
      <h1 class="logo">
        <span class="icon">♻️</span>
        二手手机回收系统
      </h1>
      <p class="subtitle">环保回收 · 专业估价 · 上门服务</p>
    </header>

    <!-- 卡片1：估价与下单 -->
    <section class="card">
      <div class="card-header">
        <span class="step-badge">1</span>
        <h2>手机估价与下单</h2>
      </div>

      <!-- 表单网格 -->
      <div class="form-grid">
        <div class="form-group">
          <span class="label-text">📱 选择机型</span>
          <select v-model.number="form.phoneId">
            <option :value="0" disabled>请选择机型</option>
            <option v-for="phone in phones" :key="phone.id" :value="phone.id">
              {{ phone.brand }} {{ phone.model }}（{{ phone.storage }}）
            </option>
          </select>
        </div>

        <div class="form-group">
          <span class="label-text">✨ 成色</span>
          <select v-model="form.appearance">
            <option value="excellent">⭐ 优秀</option>
            <option value="good">👍 良好</option>
            <option value="fair">👌 一般</option>
            <option value="poor">⚠️ 较差</option>
          </select>
        </div>

        <div class="form-group">
          <span class="label-text">🔋 电池健康度</span>
          <input type="number" min="0" max="100" v-model.number="form.batteryHealth" placeholder="0 - 100" />
        </div>

        <div class="form-group">
          <span class="label-text">👤 姓名</span>
          <input v-model.trim="form.sellerName" placeholder="请输入您的姓名" />
        </div>

        <div class="form-group">
          <span class="label-text">📞 联系方式</span>
          <input
            type="tel"
            v-model.trim="form.contact"
            placeholder="请输入11位手机号码"
            maxlength="11"
            pattern="\d{11}"
            autocomplete="tel"
          />
          <span v-if="form.contact && !/^\d{11}$/.test(form.contact)" class="field-hint">
            ⚠️ 联系方式必须为11位数字
          </span>
        </div>
      </div>

      <!-- 定位获取地址 -->
      <div class="location-section" :class="{ 'has-location': locationSuccess || form.manualCity }">
        <div class="section-label">📍 回收地址（定位服务）</div>
        <div class="location-row">
          <button
            type="button"
            @click="getLocation"
            :disabled="locationLoading"
            class="btn-locate"
          >
            <span v-if="locationLoading">⏳ 正在定位...</span>
            <span v-else-if="locationSuccess">📍 重新定位</span>
            <span v-else>🎯 获取当前位置</span>
          </button>

          <span v-if="locationSuccess && locationAddress" class="location-status success">
            ✅ 已定位到：{{ locationAddress }}
          </span>
          <span v-if="locationError" class="location-status error">
            ❌ {{ locationError }}
          </span>
        </div>

        <!-- 手动输入城市（逆地理编码失败时显示） -->
        <div class="form-grid" style="margin-top: 10px;">
          <div v-if="showManualInput" class="form-group">
            <span class="label-text">🏙️ 所在城市</span>
            <input
              v-model.trim="form.manualCity"
              placeholder="例如：广东省广州市"
            />
          </div>
          <div class="form-group">
            <span class="label-text">📝 详细地址</span>
            <input
              v-model.trim="form.detailAddress"
              placeholder="如：XX区XX路XX小区3栋2单元101"
              autocomplete="street-address"
            />
          </div>
        </div>
      </div>

      <!-- 复选框 -->
      <div class="checkbox-group" style="margin-top: 16px;">
        <label class="checkbox-label">
          <input type="checkbox" v-model="form.screenDamaged" />
          💔 屏幕破损
        </label>
        <label class="checkbox-label">
          <input type="checkbox" v-model="form.canBoot" />
          ✅ 可以正常开机
        </label>
      </div>

      <!-- 操作按钮 -->
      <div class="btn-group" style="margin-top: 18px;">
        <button class="btn-primary" @click="evaluatePrice" :disabled="loading">
          💰 先估价
        </button>
        <button class="btn-accent" @click="createOrder" :disabled="loading">
          📋 确认下单
        </button>
      </div>

      <!-- 估价结果 -->
      <div v-if="estimate" class="estimate-card">
        <span style="font-size: 22px;">💵</span>
        <span>预估回收价：</span>
        <span class="price">{{ estimate.estimatedPrice }}</span>
        <span class="price-unit">元</span>
        <span class="tag">{{ estimate.pricingNote }}</span>
      </div>

      <!-- 消息 -->
      <div v-if="message" class="message-bar" :class="message.includes('成功') ? 'success' : 'error'">
        {{ message }}
      </div>
    </section>

    <!-- 卡片2：订单管理 -->
    <section class="card">
      <div class="card-header">
        <span class="step-badge">2</span>
        <h2>订单管理</h2>
      </div>

      <div class="toolbar">
        <span style="font-size: 13px; color: var(--text-secondary);">
          共 <b>{{ orders.length }}</b> 个订单
        </span>
        <button class="btn-refresh" @click="loadOrders">
          🔄 刷新订单
        </button>
      </div>

      <div class="table-wrap">
        <table v-if="orders.length > 0">
          <thead>
            <tr>
              <th>订单编号</th>
              <th>机型 ID</th>
              <th>联系人</th>
              <th>预估价格</th>
              <th>状态</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="order in orders" :key="order.id">
              <td><b>#{{ order.id }}</b></td>
              <td>{{ order.phoneId }}</td>
              <td>
                <div>{{ order.sellerName }}</div>
                <div style="font-size:12px;color:var(--text-muted)">{{ order.contact }}</div>
              </td>
              <td>
                <b style="color:var(--primary-dark)">{{ order.estimatedPrice }}</b> 元
              </td>
              <td>
                <span class="status-tag" :class="'status-' + order.status">
                  {{ order.status }}
                </span>
              </td>
              <td>
                <select
                  class="status-select"
                  :value="order.status"
                  @change="updateStatus(order.id, $event.target.value)"
                >
                  <option value="待确认">⏳ 待确认</option>
                  <option value="已预约上门">🏠 已预约上门</option>
                  <option value="已完成回收">✅ 已完成回收</option>
                  <option value="已取消">❌ 已取消</option>
                </select>
              </td>
            </tr>
          </tbody>
        </table>

        <div v-else class="empty-state">
          <div class="empty-icon">📭</div>
          <p>暂无订单，快去下一个吧~</p>
        </div>
      </div>
    </section>

    <!-- 卡片3：AI 智能咨询 -->
    <section class="card">
      <div class="card-header">
        <span class="step-badge" style="background: linear-gradient(135deg, #8b5cf6, #7c3aed);">AI</span>
        <h2>AI 智能咨询</h2>
        <span style="font-size:12px;color:var(--text-muted);margin-left:auto;">Powered by DeepSeek</span>
      </div>

      <!-- 聊天区域 -->
      <div class="chat-container" ref="chatContainer">
        <div v-if="chatMessages.length === 0" class="chat-welcome">
          <div class="chat-welcome-icon">🤖</div>
          <p><b>你好！我是小回，你的二手手机回收顾问。</b></p>
          <p>你可以问我：</p>
          <div class="chat-suggestions">
            <button class="chat-suggestion-btn" @click="sendSuggestion('我的 iPhone 13 用了两年，屏幕完好，大概能卖多少钱？')">
              💰 估价咨询
            </button>
            <button class="chat-suggestion-btn" @click="sendSuggestion('回收手机的流程是什么样的？需要注意什么？')">
              📋 回收流程
            </button>
            <button class="chat-suggestion-btn" @click="sendSuggestion('卖手机前如何彻底清除个人数据？')">
              🔒 数据安全
            </button>
            <button class="chat-suggestion-btn" @click="sendSuggestion('手机电池健康度多少就该换了？')">
              🔋 电池建议
            </button>
          </div>
        </div>

        <div
          v-for="(msg, idx) in chatMessages"
          :key="idx"
          class="chat-message"
          :class="msg.role"
        >
          <div class="chat-avatar">{{ msg.role === 'user' ? '👤' : '🤖' }}</div>
          <div class="chat-bubble">{{ msg.content }}</div>
        </div>

        <div v-if="chatLoading" class="chat-message assistant">
          <div class="chat-avatar">🤖</div>
          <div class="chat-bubble typing">
            <span></span><span></span><span></span>
          </div>
        </div>
      </div>

      <!-- 输入区域 -->
      <div class="chat-input-row">
        <input
          v-model.trim="chatInput"
          placeholder="输入你的问题..."
          @keydown.enter="sendMessage"
          :disabled="chatLoading"
          class="chat-input"
        />
        <button
          @click="sendMessage"
          :disabled="chatLoading || !chatInput"
          class="btn-send"
        >
          {{ chatLoading ? '⏳' : '📤' }}
        </button>
      </div>
    </section>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'

const apiBase = 'http://localhost:8080/api'
const phones = ref([])
const orders = ref([])
const estimate = ref(null)
const loading = ref(false)
const message = ref('')

// 定位相关状态
const locationLoading = ref(false)
const locationError = ref('')
const locationSuccess = ref(false)
const locationAddress = ref('') // 逆地理编码后的省市名称
const showManualInput = ref(false) // 定位失败时显示手动输入

const form = reactive({
  phoneId: 0,
  appearance: 'good',
  batteryHealth: 90,
  screenDamaged: false,
  canBoot: true,
  sellerName: '',
  contact: '',
  latitude: 0,
  longitude: 0,
  detailAddress: '',
  manualCity: ''
})

async function request(path, options = {}) {
  const response = await fetch(`${apiBase}${path}`, {
    headers: { 'Content-Type': 'application/json' },
    ...options
  })
  if (!response.ok) {
    const text = await response.text()
    throw new Error(text || '请求失败')
  }
  return response.json()
}

async function loadPhones() {
  phones.value = await request('/phones')
}

async function loadOrders() {
  orders.value = await request('/orders')
}

// 使用浏览器定位API获取当前位置，并逆地理编码为省市名称
async function getLocation() {
  if (!navigator.geolocation) {
    locationError.value = '当前浏览器不支持定位功能，请手动填写城市'
    showManualInput.value = true
    return
  }

  locationLoading.value = true
  locationError.value = ''
  locationSuccess.value = false
  locationAddress.value = ''

  navigator.geolocation.getCurrentPosition(
    async (position) => {
      form.latitude = position.coords.latitude
      form.longitude = position.coords.longitude
      locationSuccess.value = true

      // 通过后端代理调用逆地理编码
      try {
        const data = await request(`/location/reverse?lat=${form.latitude}&lng=${form.longitude}`)
        locationAddress.value = data.display || ''
        showManualInput.value = false // GPS 解析成功
      } catch (e) {
        locationError.value = '未能解析省市名称，请手动填写'
        showManualInput.value = true
      }

      locationLoading.value = false
    },
    (error) => {
      locationLoading.value = false
      locationSuccess.value = false
      showManualInput.value = true
      switch (error.code) {
        case error.PERMISSION_DENIED:
          locationError.value = '定位权限被拒绝，请手动填写城市'
          break
        case error.POSITION_UNAVAILABLE:
          locationError.value = '无法获取位置信息，请手动填写城市'
          break
        case error.TIMEOUT:
          locationError.value = '获取位置超时，请手动填写城市'
          break
        default:
          locationError.value = '获取位置失败，请手动填写城市'
      }
    },
    {
      enableHighAccuracy: true,
      timeout: 10000,
      maximumAge: 0
    }
  )
}

function validateForm() {
  if (!form.phoneId) return '请先选择手机型号'
  if (form.batteryHealth < 0 || form.batteryHealth > 100) return '电池健康度必须在 0 到 100'
  if (form.sellerName && !form.sellerName.trim()) return '请输入姓名'
  // 联系方式验证：必须为11位数字
  if (form.contact && !/^\d{11}$/.test(form.contact)) return '联系方式必须为11位数字'
  return ''
}

async function evaluatePrice() {
  const error = validateForm()
  if (error) {
    message.value = error
    return
  }
  loading.value = true
  message.value = ''
  try {
    estimate.value = await request('/evaluations', {
      method: 'POST',
      body: JSON.stringify({
        phoneId: form.phoneId,
        appearance: form.appearance,
        batteryHealth: form.batteryHealth,
        screenDamaged: form.screenDamaged,
        canBoot: form.canBoot
      })
    })
  } catch (e) {
    message.value = `估价失败：${e.message}`
  } finally {
    loading.value = false
  }
}

async function createOrder() {
  const error = validateForm()
  if (error) {
    message.value = error
    return
  }
  if (!form.sellerName || !form.contact) {
    message.value = '请填写姓名和联系方式'
    return
  }
  if (!/^\d{11}$/.test(form.contact)) {
    message.value = '联系方式必须为11位数字'
    return
  }
  // 定位或手动填写城市二选一
  const cityInfo = locationAddress.value || form.manualCity
  if (!cityInfo) {
    message.value = '请先获取定位或手动填写所在城市'
    return
  }
  if (!form.detailAddress) {
    message.value = '请填写详细地址'
    return
  }
  loading.value = true
  message.value = ''
  try {
    // 组装完整地址：省市 + 详细地址
    const fullAddress = `${cityInfo} ${form.detailAddress}`
    await request('/orders', {
      method: 'POST',
      body: JSON.stringify({
        phoneId: form.phoneId,
        sellerName: form.sellerName,
        contact: form.contact,
        address: fullAddress,
        latitude: form.latitude,
        longitude: form.longitude,
        appearance: form.appearance,
        batteryHealth: form.batteryHealth,
        screenDamaged: form.screenDamaged,
        canBoot: form.canBoot
      })
    })
    message.value = '下单成功'
    await loadOrders()
  } catch (e) {
    message.value = `下单失败：${e.message}`
  } finally {
    loading.value = false
  }
}

async function updateStatus(orderId, status) {
  try {
    await request(`/orders/${orderId}/status`, {
      method: 'PATCH',
      body: JSON.stringify({ status })
    })
    await loadOrders()
  } catch (e) {
    message.value = `更新状态失败：${e.message}`
  }
}

// ============================================
// AI 咨询相关
// ============================================
const chatMessages = ref([])
const chatInput = ref('')
const chatLoading = ref(false)
const chatContainer = ref(null)

function scrollChatToBottom() {
  // nextTick 等待 DOM 更新后滚动
  import('vue').then(({ nextTick }) => {
    nextTick(() => {
      if (chatContainer.value) {
        chatContainer.value.scrollTop = chatContainer.value.scrollHeight
      }
    })
  })
}

async function sendMessage() {
  const msg = chatInput.value.trim()
  if (!msg || chatLoading.value) return

  // 添加用户消息
  chatMessages.value.push({ role: 'user', content: msg })
  chatInput.value = ''
  scrollChatToBottom()

  // 构建历史消息（取最近 10 轮对话）
  const history = chatMessages.value
    .slice(0, -1) // 排除刚添加的用户消息
    .slice(-20)    // 最多 20 条历史
    .map(m => ({ role: m.role, content: m.content }))

  chatLoading.value = true
  try {
    const response = await fetch(`${apiBase}/ai/chat`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ message: msg, history })
    })
    if (!response.ok) {
      const text = await response.text()
      throw new Error(text || 'AI 服务暂不可用')
    }
    const data = await response.json()
    chatMessages.value.push({ role: 'assistant', content: data.reply })
  } catch (e) {
    chatMessages.value.push({
      role: 'assistant',
      content: `抱歉，AI 服务暂时不可用：${e.message}`
    })
  } finally {
    chatLoading.value = false
    scrollChatToBottom()
  }
}

function sendSuggestion(text) {
  chatInput.value = text
  sendMessage()
}

onMounted(async () => {
  try {
    await loadPhones()
    await loadOrders()
  } catch (e) {
    message.value = `初始化失败：${e.message}`
  }
})
</script>

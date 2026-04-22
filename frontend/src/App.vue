<template>
  <div class="container">
    <h1>二手手机回收系统</h1>

    <section class="card">
      <h2>1. 手机估价与下单</h2>
      <div class="grid">
        <label>
          选择机型
          <select v-model.number="form.phoneId">
            <option :value="0" disabled>请选择</option>
            <option v-for="phone in phones" :key="phone.id" :value="phone.id">
              {{ phone.brand }} {{ phone.model }} ({{ phone.storage }})
            </option>
          </select>
        </label>
        <label>
          成色
          <select v-model="form.appearance">
            <option value="excellent">优秀</option>
            <option value="good">良好</option>
            <option value="fair">一般</option>
            <option value="poor">较差</option>
          </select>
        </label>
        <label>
          电池健康度(0-100)
          <input type="number" min="0" max="100" v-model.number="form.batteryHealth" />
        </label>
        <label>
          姓名
          <input v-model.trim="form.sellerName" placeholder="请输入姓名" />
        </label>
        <label>
          联系方式
          <input v-model.trim="form.contact" placeholder="手机号" />
        </label>
        <label>
          回收地址
          <input v-model.trim="form.address" placeholder="请输入地址" />
        </label>
      </div>

      <div class="grid" style="margin-top: 10px;">
        <label><input type="checkbox" v-model="form.screenDamaged" /> 屏幕破损</label>
        <label><input type="checkbox" v-model="form.canBoot" /> 可以正常开机</label>
      </div>

      <div class="grid" style="margin-top: 12px;">
        <button @click="evaluatePrice" :disabled="loading">先估价</button>
        <button class="secondary" @click="createOrder" :disabled="loading">确认下单</button>
      </div>

      <p v-if="estimate" style="margin-top: 12px;">
        预估回收价：<b>{{ estimate.estimatedPrice }} 元</b>
        <span class="tag">{{ estimate.pricingNote }}</span>
      </p>
      <p v-if="message">{{ message }}</p>
    </section>

    <section class="card">
      <h2>2. 订单管理</h2>
      <button @click="loadOrders" style="max-width: 180px; margin-bottom: 10px;">刷新订单</button>
      <table>
        <thead>
          <tr>
            <th>订单ID</th>
            <th>机型ID</th>
            <th>联系人</th>
            <th>预估价格</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="order in orders" :key="order.id">
            <td>{{ order.id }}</td>
            <td>{{ order.phoneId }}</td>
            <td>{{ order.sellerName }} / {{ order.contact }}</td>
            <td>{{ order.estimatedPrice }} 元</td>
            <td><span class="tag">{{ order.status }}</span></td>
            <td>
              <select :value="order.status" @change="updateStatus(order.id, $event.target.value)">
                <option value="待确认">待确认</option>
                <option value="已预约上门">已预约上门</option>
                <option value="已完成回收">已完成回收</option>
                <option value="已取消">已取消</option>
              </select>
            </td>
          </tr>
        </tbody>
      </table>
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

const form = reactive({
  phoneId: 0,
  appearance: 'good',
  batteryHealth: 90,
  screenDamaged: false,
  canBoot: true,
  sellerName: '',
  contact: '',
  address: ''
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

function validateForm() {
  if (!form.phoneId) return '请先选择手机型号'
  if (form.batteryHealth < 0 || form.batteryHealth > 100) return '电池健康度必须在 0 到 100'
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
  if (!form.sellerName || !form.contact || !form.address) {
    message.value = '请填写姓名、联系方式和地址'
    return
  }
  loading.value = true
  message.value = ''
  try {
    await request('/orders', {
      method: 'POST',
      body: JSON.stringify({
        phoneId: form.phoneId,
        sellerName: form.sellerName,
        contact: form.contact,
        address: form.address,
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

onMounted(async () => {
  try {
    await loadPhones()
    await loadOrders()
  } catch (e) {
    message.value = `初始化失败：${e.message}`
  }
})
</script>

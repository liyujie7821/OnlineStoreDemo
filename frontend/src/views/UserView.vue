<template>
  <div class="page">
    <el-row :gutter="16">
      <el-col :span="24" :md="12">
        <el-card shadow="never" class="card">
          <template #header>
            <div class="card-header">
              <span>我的钱包</span>
              <el-button link type="primary" :loading="walletLoading" @click="loadWallet">刷新</el-button>
            </div>
          </template>
          <el-statistic
            title="当前余额 (CNY)"
            :value="displayBalance"
            :precision="2"
            :key="displayBalance"
          />
        </el-card>
      </el-col>

      <el-col :span="24" :md="12">
        <el-card shadow="never" class="card">
          <template #header><span>充值</span></template>
          <el-form label-width="72px" @submit.prevent>
            <el-form-item label="金额">
              <el-input-number v-model="rechargeForm.amount" :min="0.01" :step="10" :precision="2" style="width: 100%" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="rechargeLoading" @click="onRecharge">充值</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" class="card mt-16">
      <template #header>
        <div class="card-header">
          <span>账户流水</span>
          <el-button link type="primary" :loading="ledgerLoading" @click="loadLedgers">刷新</el-button>
        </div>
      </template>
      <el-table v-loading="ledgerLoading" :data="ledgers" empty-text="暂无流水记录">
        <el-table-column label="时间" min-width="160">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="类型" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="ledgerTagType(row.changeType)">{{ ledgerTypeLabel(row.changeType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="变动 (CNY)" width="120">
          <template #default="{ row }">
            <span :class="Number(row.amount) >= 0 ? 'amount-plus' : 'amount-minus'">
              {{ formatLedgerAmount(row.amount) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="余额 (CNY)" width="110">
          <template #default="{ row }">{{ formatMoney(row.balanceAfter) }}</template>
        </el-table-column>
        <el-table-column prop="bizRef" label="业务单号" min-width="110" />
        <el-table-column prop="remark" label="备注" min-width="100" />
      </el-table>
    </el-card>

    <el-card shadow="never" class="card mt-16">
      <template #header>
        <div class="card-header">
          <span>选购商品</span>
          <el-button link type="primary" :loading="catalogLoading" @click="loadCatalog">刷新列表</el-button>
        </div>
      </template>

      <el-table
        v-loading="catalogLoading"
        :data="products"
        highlight-current-row
        @current-change="onSelectProduct"
        empty-text="暂无在售商品，请商家先上架"
      >
        <el-table-column prop="name" label="商品名称" min-width="140" />
        <el-table-column label="单价 (CNY)" width="120">
          <template #default="{ row }">{{ formatMoney(row.price) }}</template>
        </el-table-column>
        <el-table-column prop="quantity" label="库存" width="80" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag size="small" type="success">{{ row.status === 'ON_SALE' ? '在售' : row.status }}</el-tag>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="selectedProduct" class="checkout mt-16">
        <div class="checkout-summary">
          已选：<strong>{{ selectedProduct.name }}</strong>
          · 单价 {{ formatMoney(selectedProduct.price) }} CNY
          · 库存 {{ selectedProduct.quantity }}
        </div>
        <el-form inline @submit.prevent>
          <el-form-item label="购买数量">
            <el-input-number
              v-model="buyQuantity"
              :min="1"
              :max="Math.max(selectedProduct.quantity, 1)"
            />
          </el-form-item>
          <el-form-item>
            <el-button
              type="primary"
              :loading="orderLoading"
              :disabled="selectedProduct.quantity <= 0"
              @click="onCreateOrder"
            >
              提交订单
            </el-button>
          </el-form-item>
        </el-form>
        <div class="checkout-total">
          应付：{{ formatMoney(selectedProduct.price * buyQuantity) }} CNY
        </div>
        <el-alert
          type="info"
          :closable="false"
          show-icon
          class="mt-8"
          title="先下单后付款"
          description="提交订单后不会立即扣款。请在「我的订单」中点击「去付款」完成支付；余额不足时可先充值再付款。待付款订单 10 分钟内有效。"
        />
      </div>
    </el-card>

    <el-card shadow="never" class="card mt-16">
      <template #header>
        <div class="card-header">
          <span>我的订单</span>
          <el-button link type="primary" :loading="ordersLoading" @click="loadOrders">刷新</el-button>
        </div>
      </template>

      <el-table v-loading="ordersLoading" :data="orders" empty-text="暂无订单">
        <el-table-column prop="orderId" label="订单号" width="90" />
        <el-table-column label="商品" min-width="120">
          <template #default="{ row }">{{ productName(row.skuId) }}</template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="70" />
        <el-table-column label="总额 (CNY)" width="110">
          <template #default="{ row }">{{ formatMoney(row.totalAmount) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="statusTagType(row.status)">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="付款截止" min-width="160">
          <template #default="{ row }">
            {{ row.status === 'PENDING' ? formatDateTime(row.expireAt) : '—' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="110" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'PENDING'"
              type="primary"
              size="small"
              :loading="payingOrderId === row.orderId"
              @click="onPayOrder(row)"
            >
              去付款
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getUserWallet, listUserLedgers, rechargeUser } from '@/api/wallet'
import { listCatalog } from '@/api/product'
import { createOrder, listUserOrders, payOrder } from '@/api/order'
import { DEMO_USER_ID } from '@/constants/demo'
import type { OrderResponse, ProductResponse, WalletLedgerResponse, WalletResponse } from '@/types'
import { formatMoney, newIdempotencyKey, unwrap } from '@/utils/api'

const walletLoading = ref(false)
const ledgerLoading = ref(false)
const rechargeLoading = ref(false)
const catalogLoading = ref(false)
const orderLoading = ref(false)
const ordersLoading = ref(false)
const payingOrderId = ref<number | null>(null)

const wallet = ref<WalletResponse | null>(null)
const ledgers = ref<WalletLedgerResponse[]>([])
const products = ref<ProductResponse[]>([])
const selectedProduct = ref<ProductResponse | null>(null)
const buyQuantity = ref(1)
const orders = ref<OrderResponse[]>([])

const rechargeForm = ref({ amount: 100 })

const displayBalance = computed(() => Number(wallet.value?.balance ?? 0))

function productName(skuId: number) {
  return products.value.find(p => p.skuId === skuId)?.name ?? `SKU #${skuId}`
}

function statusLabel(status: string) {
  const map: Record<string, string> = {
    PENDING: '待付款',
    PAID: '已支付',
    CANCELLED: '已取消',
  }
  return map[status] ?? status
}

function statusTagType(status: string) {
  if (status === 'PENDING') return 'warning'
  if (status === 'PAID') return 'success'
  if (status === 'CANCELLED') return 'info'
  return 'info'
}

function formatDateTime(value?: string) {
  if (!value) return '—'
  return new Date(value).toLocaleString('zh-CN')
}

function ledgerTypeLabel(changeType: string) {
  const map: Record<string, string> = {
    RECHARGE: '充值',
    DEBIT: '支付',
    CREDIT: '入账',
  }
  return map[changeType] ?? changeType
}

function ledgerTagType(changeType: string) {
  if (changeType === 'RECHARGE') return 'success'
  if (changeType === 'DEBIT') return 'danger'
  if (changeType === 'CREDIT') return 'success'
  return 'info'
}

function formatLedgerAmount(amount: number) {
  const n = Number(amount)
  const prefix = n >= 0 ? '+' : ''
  return `${prefix}${formatMoney(n)}`
}

async function loadWallet() {
  walletLoading.value = true
  try {
    const data = unwrap(await getUserWallet(DEMO_USER_ID))
    wallet.value = { ...data, balance: Number(data.balance) }
  } catch (e) {
    ElMessage.error(e instanceof Error ? e.message : '查询钱包失败')
  } finally {
    walletLoading.value = false
  }
}

async function loadLedgers() {
  ledgerLoading.value = true
  try {
    const rows = unwrap(await listUserLedgers(DEMO_USER_ID))
    ledgers.value = rows.map(row => ({
      ...row,
      amount: Number(row.amount),
      balanceAfter: Number(row.balanceAfter),
    }))
  } catch (e) {
    ElMessage.error(e instanceof Error ? e.message : '加载流水失败')
  } finally {
    ledgerLoading.value = false
  }
}

async function loadCatalog() {
  catalogLoading.value = true
  try {
    products.value = unwrap(await listCatalog())
    if (selectedProduct.value) {
      selectedProduct.value = products.value.find(p => p.skuId === selectedProduct.value!.skuId) ?? null
    }
    if (!selectedProduct.value && products.value.length > 0) {
      selectedProduct.value = products.value[0]
      buyQuantity.value = 1
    }
  } catch (e) {
    ElMessage.error(e instanceof Error ? e.message : '加载商品失败')
  } finally {
    catalogLoading.value = false
  }
}

async function loadOrders() {
  ordersLoading.value = true
  try {
    orders.value = unwrap(await listUserOrders(DEMO_USER_ID))
  } catch (e) {
    ElMessage.error(e instanceof Error ? e.message : '加载订单失败')
  } finally {
    ordersLoading.value = false
  }
}

function onSelectProduct(row: ProductResponse | undefined) {
  selectedProduct.value = row ?? null
  buyQuantity.value = 1
}

async function onRecharge() {
  rechargeLoading.value = true
  const idempotencyKey = newIdempotencyKey('recharge')
  try {
    unwrap(
      await rechargeUser(
        DEMO_USER_ID,
        { amount: rechargeForm.value.amount, currency: 'CNY' },
        idempotencyKey,
      ),
    )
    await loadWallet()
    await loadLedgers()
    ElMessage.success(`充值成功，当前余额 ${formatMoney(displayBalance.value)} CNY`)
  } catch (e) {
    ElMessage.error(e instanceof Error ? e.message : '充值失败')
  } finally {
    rechargeLoading.value = false
  }
}

async function onCreateOrder() {
  if (!selectedProduct.value) return
  orderLoading.value = true
  try {
    const order = unwrap(
      await createOrder({
        userId: DEMO_USER_ID,
        merchantId: selectedProduct.value.merchantId,
        skuId: selectedProduct.value.skuId,
        quantity: buyQuantity.value,
      }),
    )
    ElMessage.success(`订单已创建（${order.orderId}），请在下方点击「去付款」完成支付`)
    await loadOrders()
  } catch (e) {
    ElMessage.error(e instanceof Error ? e.message : '下单失败')
  } finally {
    orderLoading.value = false
  }
}

async function onPayOrder(order: OrderResponse) {
  payingOrderId.value = order.orderId
  try {
    const paid = unwrap(await payOrder(order.orderId, DEMO_USER_ID))
    ElMessage.success(`支付成功，订单号 ${paid.orderId}`)
    await Promise.all([loadWallet(), loadLedgers(), loadCatalog(), loadOrders()])
  } catch (e) {
    const msg = e instanceof Error ? e.message : '支付失败'
    ElMessage.error(msg)
    if (msg.includes('余额不足')) {
      ElMessage.info('余额不足时可先充值，再回来点击「去付款」')
    }
    await loadOrders()
  } finally {
    payingOrderId.value = null
  }
}

onMounted(async () => {
  await Promise.all([loadWallet(), loadLedgers(), loadCatalog(), loadOrders()])
})
</script>

<style scoped>
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-weight: 600;
}

.mt-8 { margin-top: 8px; }
.mt-16 { margin-top: 16px; }

.checkout {
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.checkout-summary {
  margin-bottom: 12px;
  color: #606266;
}

.checkout-total {
  margin-top: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.amount-plus {
  color: #67c23a;
  font-weight: 600;
}

.amount-minus {
  color: #f56c6c;
  font-weight: 600;
}
</style>

<template>
  <div class="page">
    <el-row :gutter="16">
      <el-col :span="24">
        <el-card shadow="never" class="card">
          <template #header>
            <div class="card-header">
              <span>商户钱包</span>
              <el-button link type="primary" :loading="walletLoading" @click="loadWallet">刷新</el-button>
            </div>
          </template>
          <el-statistic title="当前余额 (CNY)" :value="wallet?.balance ?? 0" :precision="2" />
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" class="card mt-16">
      <template #header>
        <div class="card-header">
          <span>收款流水</span>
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
          <span>本店商品</span>
          <el-button link type="primary" :loading="productsLoading" @click="loadProducts">刷新</el-button>
        </div>
      </template>

      <el-table v-loading="productsLoading" :data="products" empty-text="暂无商品，请先上架">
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
    </el-card>

    <el-card shadow="never" class="card mt-16">
      <template #header><span>商品管理</span></template>
      <el-tabs v-model="activeTab">
        <el-tab-pane label="上架商品" name="list">
          <el-form label-width="96px" class="form-block" @submit.prevent>
            <el-form-item label="商品名称">
              <el-input v-model="listForm.name" placeholder="例如：无线鼠标" />
            </el-form-item>
            <el-form-item label="单价 (CNY)">
              <el-input-number v-model="listForm.price" :min="0.01" :precision="2" :step="1" />
            </el-form-item>
            <el-form-item label="初始库存">
              <el-input-number v-model="listForm.initialQuantity" :min="0" :step="1" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="listLoading" @click="onListProduct">确认上架</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="补货" name="restock">
          <el-form label-width="96px" class="form-block" @submit.prevent>
            <el-form-item label="选择商品">
              <el-select v-model="restockForm.skuId" placeholder="请选择已有商品" style="width: 100%">
                <el-option
                  v-for="p in products"
                  :key="p.skuId"
                  :label="`${p.name}（库存 ${p.quantity}）`"
                  :value="p.skuId"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="补货数量">
              <el-input-number v-model="restockForm.quantity" :min="1" :step="1" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="restockLoading" :disabled="!restockForm.skuId" @click="onRestock">
                确认补货
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <el-card shadow="never" class="card mt-16">
      <template #header><span>日结对账</span></template>
      <el-form label-width="88px" @submit.prevent>
        <el-form-item label="结算日期">
          <el-date-picker
            v-model="settlementDate"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="默认昨天"
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item>
          <el-button :loading="queryLoading" @click="onQuerySettlement">查询</el-button>
          <el-button type="primary" :loading="runLoading" @click="onRunSettlement">执行日结</el-button>
        </el-form-item>
      </el-form>

      <el-descriptions v-if="settlement" title="结算结果" :column="2" border class="mt-16">
        <el-descriptions-item label="日期">{{ settlement.settlementDate }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ settlement.status }}</el-descriptions-item>
        <el-descriptions-item label="当日销售额">{{ formatMoney(settlement.soldAmount) }} CNY</el-descriptions-item>
        <el-descriptions-item label="商户余额（快照）">{{ formatMoney(settlement.accountBalance) }} CNY</el-descriptions-item>
        <el-descriptions-item label="对账一致">
          <el-tag :type="settlement.matched ? 'success' : 'danger'">
            {{ settlement.matched ? '是' : '否' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="说明" :span="2">
          对账规则：当日已支付订单金额 = 当日商户收款流水；余额为结算时快照，可与当日销售额不同。
        </el-descriptions-item>
      </el-descriptions>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { getMerchantWallet, listMerchantLedgers } from '@/api/wallet'
import { createProduct, listMerchantProducts, restockProduct } from '@/api/product'
import { getSettlement, runSettlement } from '@/api/settlement'
import { DEMO_MERCHANT_ID } from '@/constants/demo'
import type { MerchantWalletResponse, ProductResponse, SettlementResponse, WalletLedgerResponse } from '@/types'
import { formatMoney, todayString, unwrap } from '@/utils/api'

const walletLoading = ref(false)
const ledgerLoading = ref(false)
const productsLoading = ref(false)
const listLoading = ref(false)
const restockLoading = ref(false)
const queryLoading = ref(false)
const runLoading = ref(false)

const wallet = ref<MerchantWalletResponse | null>(null)
const ledgers = ref<WalletLedgerResponse[]>([])
const products = ref<ProductResponse[]>([])
const settlement = ref<SettlementResponse | null>(null)
const settlementDate = ref(todayString())
const activeTab = ref('list')

const listForm = ref({
  name: '',
  price: 99,
  initialQuantity: 10,
})

const restockForm = ref({
  skuId: undefined as number | undefined,
  quantity: 10,
})

watch(products, (list) => {
  if (list.length > 0 && !restockForm.value.skuId) {
    restockForm.value.skuId = list[0].skuId
  }
})

function formatDateTime(value?: string) {
  if (!value) return '—'
  return new Date(value).toLocaleString('zh-CN')
}

function ledgerTypeLabel(changeType: string) {
  const map: Record<string, string> = {
    RECHARGE: '充值',
    DEBIT: '扣款',
    CREDIT: '收款',
  }
  return map[changeType] ?? changeType
}

function ledgerTagType(changeType: string) {
  if (changeType === 'CREDIT') return 'success'
  if (changeType === 'DEBIT') return 'danger'
  if (changeType === 'RECHARGE') return 'success'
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
    wallet.value = unwrap(await getMerchantWallet(DEMO_MERCHANT_ID))
  } catch (e) {
    ElMessage.error(e instanceof Error ? e.message : '查询商户钱包失败')
  } finally {
    walletLoading.value = false
  }
}

async function loadLedgers() {
  ledgerLoading.value = true
  try {
    const rows = unwrap(await listMerchantLedgers(DEMO_MERCHANT_ID))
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

async function loadProducts() {
  productsLoading.value = true
  try {
    products.value = unwrap(await listMerchantProducts(DEMO_MERCHANT_ID))
  } catch (e) {
    ElMessage.error(e instanceof Error ? e.message : '加载商品失败')
  } finally {
    productsLoading.value = false
  }
}

async function onListProduct() {
  if (!listForm.value.name.trim()) {
    ElMessage.warning('请输入商品名称')
    return
  }
  listLoading.value = true
  try {
    const created = unwrap(
      await createProduct(DEMO_MERCHANT_ID, {
        name: listForm.value.name.trim(),
        price: listForm.value.price,
        initialQuantity: listForm.value.initialQuantity,
      }),
    )
    ElMessage.success(`「${created.name}」上架成功，库存 ${created.quantity}`)
    listForm.value.name = ''
    await loadProducts()
    restockForm.value.skuId = created.skuId
  } catch (e) {
    ElMessage.error(e instanceof Error ? e.message : '上架失败')
  } finally {
    listLoading.value = false
  }
}

async function onRestock() {
  if (!restockForm.value.skuId) return
  restockLoading.value = true
  try {
    const updated = unwrap(
      await restockProduct(DEMO_MERCHANT_ID, restockForm.value.skuId, {
        quantity: restockForm.value.quantity,
      }),
    )
    ElMessage.success(`「${updated.name}」补货成功，当前库存 ${updated.quantity}`)
    await loadProducts()
  } catch (e) {
    ElMessage.error(e instanceof Error ? e.message : '补货失败')
  } finally {
    restockLoading.value = false
  }
}

async function onQuerySettlement() {
  queryLoading.value = true
  try {
    settlement.value = unwrap(
      await getSettlement(DEMO_MERCHANT_ID, settlementDate.value || undefined),
    )
  } catch (e) {
    ElMessage.error(e instanceof Error ? e.message : '查询日结失败')
  } finally {
    queryLoading.value = false
  }
}

async function onRunSettlement() {
  runLoading.value = true
  try {
    settlement.value = unwrap(
      await runSettlement(DEMO_MERCHANT_ID, settlementDate.value || undefined),
    )
    ElMessage.success(settlement.value.matched ? '日结完成，对账一致' : '日结完成，对账不一致')
    await loadWallet()
  } catch (e) {
    ElMessage.error(e instanceof Error ? e.message : '执行日结失败')
  } finally {
    runLoading.value = false
  }
}

onMounted(async () => {
  await Promise.all([loadWallet(), loadLedgers(), loadProducts()])
})
</script>

<style scoped>
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-weight: 600;
}

.mt-16 { margin-top: 16px; }

.form-block {
  max-width: 480px;
  padding-top: 8px;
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

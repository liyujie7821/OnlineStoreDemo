<template>
  <div class="page">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>系统概览</span>
          <el-button type="primary" link :loading="healthLoading" @click="loadHealth">
            刷新连通性
          </el-button>
        </div>
      </template>

      <el-alert
        v-if="healthText"
        :title="healthText"
        :type="healthOk ? 'success' : 'error'"
        show-icon
        :closable="false"
        class="mb-16"
      />

      <el-descriptions title="Demo 种子数据" :column="1" border>
        <el-descriptions-item label="用户 ID">1 · 初始余额 1000 CNY</el-descriptions-item>
        <el-descriptions-item label="商家 ID">1 · 初始余额 0 CNY</el-descriptions-item>
        <el-descriptions-item label="SKU ID">1 · Demo SKU · 单价 99 CNY · 库存 100</el-descriptions-item>
      </el-descriptions>

      <el-divider />

      <div class="flow-title">推荐操作流程</div>
      <el-steps :active="4" align-center finish-status="success" class="steps">
        <el-step title="用户充值" description="用户页" />
        <el-step title="商家上架/补货" description="商家页" />
        <el-step title="用户下单" description="用户页" />
        <el-step title="商家日结" description="商家页" />
      </el-steps>

      <div class="actions">
        <el-button type="primary" @click="$router.push('/user')">去用户页</el-button>
        <el-button @click="$router.push('/merchant')">去商家页</el-button>
        <el-button link type="primary" href="http://localhost:8080/swagger-ui.html" target="_blank">
          Swagger 文档
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { checkHealth } from '@/api/health'
import { unwrap } from '@/utils/api'

const healthLoading = ref(false)
const healthOk = ref(false)
const healthText = ref('')

async function loadHealth() {
  healthLoading.value = true
  try {
    const data = unwrap(await checkHealth())
    healthOk.value = true
    healthText.value = `后端正常：${data.service} / ${data.status}`
  } catch (e) {
    healthOk.value = false
    healthText.value = e instanceof Error ? e.message : '无法连接后端，请先启动 store-server（8080）'
  } finally {
    healthLoading.value = false
  }
}

onMounted(loadHealth)
</script>

<style scoped>
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-weight: 600;
}

.mb-16 {
  margin-bottom: 16px;
}

.flow-title {
  font-weight: 600;
  margin-bottom: 16px;
  color: #303133;
}

.steps {
  margin: 8px 0 24px;
}

.actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}
</style>

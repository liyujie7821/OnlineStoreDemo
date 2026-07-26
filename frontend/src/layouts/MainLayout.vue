<template>
  <el-container class="layout">
    <el-header class="header">
      <div class="brand">
        <span class="title">线上商城 Demo</span>
        <el-tag size="small" type="info">模块化单体</el-tag>
      </div>
      <el-menu
        mode="horizontal"
        :default-active="activeRoute"
        router
        class="nav"
        :ellipsis="false"
      >
        <el-menu-item index="/">首页</el-menu-item>
        <el-menu-item index="/user">用户</el-menu-item>
        <el-menu-item index="/merchant">商家</el-menu-item>
      </el-menu>
    </el-header>
    <el-main class="main">
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const activeRoute = computed(() => route.path)
</script>

<style scoped>
.layout {
  min-height: 100vh;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border-bottom: 1px solid #ebeef5;
  padding: 0 24px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
}

.title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.nav {
  border-bottom: none;
  flex: 1;
  justify-content: flex-end;
  background: transparent;
}

.main {
  max-width: 960px;
  margin: 0 auto;
  width: 100%;
  padding: 24px 16px 48px;
}
</style>

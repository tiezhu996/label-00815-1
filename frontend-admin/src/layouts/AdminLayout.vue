<template>
  <el-container class="admin-layout">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapsed ? '64px' : '240px'" class="admin-sidebar">
      <div class="sidebar-header">
        <div class="logo-wrapper">
          <el-icon :size="28" color="var(--color-primary)"><Reading /></el-icon>
          <transition name="fade">
            <span v-if="!isCollapsed" class="logo-text">英语训练系统</span>
          </transition>
        </div>
      </div>

      <el-scrollbar class="sidebar-menu-scrollbar">
        <el-menu
          :default-active="activeMenu"
          :collapse="isCollapsed"
          :collapse-transition="true"
          router
          class="sidebar-menu"
          background-color="transparent"
          text-color="var(--color-neutral-600)"
          active-text-color="var(--color-primary)"
        >
          <el-menu-item
            v-for="item in menuItems"
            :key="item.path"
            :index="item.path"
            class="menu-item"
          >
            <el-icon><component :is="item.icon" /></el-icon>
            <template #title>{{ item.title }}</template>
          </el-menu-item>
        </el-menu>
      </el-scrollbar>

      <div class="sidebar-footer">
        <el-button
          :icon="isCollapsed ? 'Expand' : 'Fold'"
          text
          class="collapse-btn"
          @click="toggleCollapse"
        />
      </div>
    </el-aside>

    <!-- 主内容区 -->
    <el-container class="main-container">
      <!-- 顶部栏 -->
      <el-header class="admin-header" height="60px">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentRoute.meta?.title">
              {{ currentRoute.meta.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32" class="user-avatar">
                {{ authStore.nickname?.charAt(0) || 'A' }}
              </el-avatar>
              <span class="user-name">{{ authStore.nickname || authStore.username }}</span>
              <el-icon class="arrow-icon"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile" :icon="User">个人信息</el-dropdown-item>
                <el-dropdown-item divided command="logout" :icon="SwitchButton">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 内容区 -->
      <el-main class="admin-main">
        <router-view v-slot="{ Component, route }">
          <transition name="page" mode="out-in">
            <keep-alive :max="10">
              <component :is="Component" :key="route.path" />
            </keep-alive>
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import {
  Reading, Odometer, Collection, Headset,
  User, UserFilled, Menu, EditPen,
  ArrowDown, SwitchButton, Expand, Fold,
} from '@element-plus/icons-vue'

const route = useRoute()
const authStore = useAuthStore()
const isCollapsed = ref(false)

const currentRoute = computed(() => route)
const activeMenu = computed(() => '/' + (route.path.split('/')[1] || 'dashboard'))

const menuItems = [
  { path: '/dashboard', title: '仪表盘', icon: 'Odometer' },
  { path: '/vocabulary', title: '词汇管理', icon: 'Collection' },
  { path: '/reading', title: '阅读管理', icon: 'Reading' },
  { path: '/listening', title: '听力管理', icon: 'Headset' },
  { path: '/student', title: '学员管理', icon: 'User' },
  { path: '/admin', title: '管理员管理', icon: 'UserFilled' },
  { path: '/category', title: '分类管理', icon: 'Menu' },
  { path: '/question', title: '测试题管理', icon: 'EditPen' },
]

function toggleCollapse() {
  isCollapsed.value = !isCollapsed.value
}

function handleCommand(cmd) {
  if (cmd === 'logout') {
    authStore.logout()
  }
}
</script>

<style scoped>
.admin-layout {
  height: 100vh;
  overflow: hidden;
}

/* ---- 侧边栏 ---- */
.admin-sidebar {
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(20px) saturate(180%);
  border-right: 1px solid var(--color-neutral-200);
  display: flex;
  flex-direction: column;
  transition: width var(--duration-normal) var(--ease-default);
  overflow: hidden;
  box-shadow: 2px 0 12px rgba(15, 23, 42, 0.04);
}

.sidebar-header {
  height: 60px;
  display: flex;
  align-items: center;
  padding: 0 var(--spacing-4);
  border-bottom: 1px solid var(--color-neutral-200);
  flex-shrink: 0;
}

.logo-wrapper {
  display: flex;
  align-items: center;
  gap: var(--spacing-3);
  overflow: hidden;
  white-space: nowrap;
}

.logo-text {
  font-family: var(--font-heading);
  font-size: var(--text-lg);
  font-weight: var(--font-semibold);
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-secondary) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.sidebar-menu-scrollbar {
  flex: 1;
  overflow: hidden;
}

.sidebar-menu {
  border-right: none;
  padding: var(--spacing-2) var(--spacing-2);
}

.sidebar-menu .menu-item {
  margin-bottom: 2px;
  border-radius: var(--radius-md);
  height: 44px;
  line-height: 44px;
  transition: all var(--duration-fast) var(--ease-default);
}

.sidebar-menu .menu-item:hover {
  background: var(--color-primary-lightest);
}

.sidebar-menu .menu-item.is-active {
  background: linear-gradient(135deg, var(--color-primary-lightest) 0%, rgba(124, 58, 237, 0.06) 100%);
  color: var(--color-primary);
  font-weight: var(--font-medium);
  box-shadow: inset 3px 0 0 var(--color-primary);
}

.sidebar-footer {
  padding: var(--spacing-2);
  border-top: 1px solid var(--color-neutral-200);
  flex-shrink: 0;
}

.collapse-btn {
  width: 100%;
  justify-content: center;
  color: var(--color-neutral-500);
}
.collapse-btn:hover {
  color: var(--color-primary);
}

/* ---- 主容器 ---- */
.main-container {
  overflow: hidden;
  background: transparent;
}

/* ---- 顶部栏 ---- */
.admin-header {
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(20px) saturate(180%);
  border-bottom: 1px solid var(--color-neutral-200);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 var(--spacing-6);
  box-shadow: 0 1px 4px rgba(15, 23, 42, 0.03);
}

.header-left {
  display: flex;
  align-items: center;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: var(--spacing-2);
  cursor: pointer;
  padding: var(--spacing-1) var(--spacing-2);
  border-radius: var(--radius-md);
  transition: background var(--duration-fast);
}

.user-info:hover {
  background: var(--color-neutral-100);
}

.user-avatar {
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-secondary) 100%);
  color: #fff;
  font-weight: var(--font-semibold);
  font-size: var(--text-sm);
}

.user-name {
  font-size: var(--text-sm);
  font-weight: var(--font-medium);
  color: var(--color-neutral-700);
}

.arrow-icon {
  font-size: 12px;
  color: var(--color-neutral-400);
  transition: transform var(--duration-fast);
}

/* ---- 内容区 ---- */
.admin-main {
  padding: var(--spacing-6);
  overflow-y: auto;
  overflow-x: hidden;
  background: transparent;
}

/* ---- 过渡动画 ---- */
.fade-enter-active,
.fade-leave-active {
  transition: opacity var(--duration-fast);
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.page-enter-active {
  animation: pageSlideIn var(--duration-slow) var(--ease-out) both;
}
.page-leave-active {
  animation: pageSlideOut var(--duration-fast) var(--ease-in) both;
}

@keyframes pageSlideIn {
  from { opacity: 0; transform: translateY(12px); }
  to { opacity: 1; transform: translateY(0); }
}
@keyframes pageSlideOut {
  from { opacity: 1; }
  to { opacity: 0; }
}
</style>

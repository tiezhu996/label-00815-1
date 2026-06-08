<template>
  <div class="student-layout">
    <!-- Top Navigation Bar -->
    <header class="top-nav">
      <div class="nav-inner">
        <div class="nav-brand" @click="router.push('/')">
          <el-icon :size="28" color="var(--color-primary)"><Reading /></el-icon>
          <span class="brand-text">
            <span class="brand-main">英语训练</span>
            <span class="brand-sub">Reading & Listening</span>
          </span>
        </div>

        <!-- Desktop Navigation -->
        <nav class="nav-links desktop-nav">
          <router-link
            v-for="item in navItems"
            :key="item.path"
            :to="item.path"
            class="nav-link"
            :class="{ active: isActive(item.path) }"
          >
            <el-icon :size="18"><component :is="item.icon" /></el-icon>
            <span>{{ item.label }}</span>
          </router-link>
        </nav>

        <!-- User Area -->
        <div class="nav-user">
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-avatar-btn">
              <div class="avatar-circle">
                <el-icon :size="18"><User /></el-icon>
              </div>
              <span class="user-name desktop-only">{{ authStore.nickname || authStore.username }}</span>
              <el-icon class="desktop-only" :size="14"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><UserFilled /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item command="favorites">
                  <el-icon><Star /></el-icon>收藏词汇
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>

    <!-- Main Content -->
    <main class="main-content">
      <router-view v-slot="{ Component, route }">
        <transition name="page-fade" mode="out-in">
          <component :is="Component" :key="route.path" />
        </transition>
      </router-view>
    </main>

    <!-- Footer -->
    <footer class="app-footer">
      <div class="footer-inner">
        <p class="footer-text">
          <el-icon :size="14"><Reading /></el-icon>
          英语阅读听力训练系统 &copy; {{ new Date().getFullYear() }}
        </p>
      </div>
    </footer>

    <!-- Mobile Bottom Tab Bar -->
    <nav class="mobile-tab-bar">
      <router-link
        v-for="item in navItems"
        :key="item.path"
        :to="item.path"
        class="tab-item"
        :class="{ active: isActive(item.path) }"
      >
        <el-icon :size="22"><component :is="item.icon" /></el-icon>
        <span class="tab-label">{{ item.label }}</span>
      </router-link>
    </nav>
  </div>
</template>

<script setup>
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const navItems = [
  { path: '/', label: '首页', icon: 'HomeFilled' },
  { path: '/reading', label: '阅读', icon: 'Reading' },
  { path: '/listening', label: '听力', icon: 'Headset' },
  { path: '/profile', label: '我的', icon: 'User' },
]

function isActive(path) {
  if (path === '/') return route.path === '/'
  return route.path.startsWith(path)
}

function handleCommand(cmd) {
  if (cmd === 'profile') {
    router.push('/profile')
  } else if (cmd === 'favorites') {
    router.push('/favorites')
  } else if (cmd === 'logout') {
    authStore.logout()
  }
}
</script>

<style scoped>
.student-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

/* ===== Top Nav ===== */
.top-nav {
  position: sticky;
  top: 0;
  z-index: var(--z-sticky);
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(16px) saturate(180%);
  -webkit-backdrop-filter: blur(16px) saturate(180%);
  border-bottom: 1px solid var(--border-default);
  box-shadow: var(--shadow-xs);
}

.nav-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 var(--space-6);
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--space-8);
}

.nav-brand {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  cursor: pointer;
  flex-shrink: 0;
  transition: opacity var(--transition-fast);
}

.nav-brand:hover {
  opacity: 0.8;
}

.brand-text {
  display: flex;
  flex-direction: column;
  line-height: 1.2;
}

.brand-main {
  font-family: var(--font-heading);
  font-weight: var(--font-bold);
  font-size: var(--text-lg);
  color: var(--text-primary);
}

.brand-sub {
  font-family: var(--font-heading);
  font-size: var(--text-xs);
  color: var(--text-tertiary);
  letter-spacing: 0.5px;
}

/* Desktop Nav Links */
.desktop-nav {
  display: flex;
  align-items: center;
  gap: var(--space-1);
}

.nav-link {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  padding: var(--space-2) var(--space-4);
  border-radius: var(--radius-md);
  font-size: var(--text-sm);
  font-weight: var(--font-medium);
  color: var(--text-secondary);
  text-decoration: none;
  transition: all var(--transition-fast);
  position: relative;
}

.nav-link:hover {
  color: var(--color-primary);
  background: var(--color-primary-lightest);
}

.nav-link.active {
  color: var(--color-primary);
  background: var(--color-primary-lightest);
  font-weight: var(--font-semibold);
}

.nav-link.active::after {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 50%;
  transform: translateX(-50%);
  width: 20px;
  height: 3px;
  background: var(--color-primary);
  border-radius: var(--radius-full);
}

/* User Area */
.nav-user {
  flex-shrink: 0;
}

.user-avatar-btn {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  padding: var(--space-1) var(--space-3);
  border-radius: var(--radius-full);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.user-avatar-btn:hover {
  background: var(--color-neutral-100);
}

.avatar-circle {
  width: 36px;
  height: 36px;
  border-radius: var(--radius-full);
  background: linear-gradient(135deg, var(--color-primary-lighter), var(--color-secondary-lighter));
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.user-name {
  font-size: var(--text-sm);
  font-weight: var(--font-medium);
  color: var(--text-primary);
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* ===== Main Content ===== */
.main-content {
  flex: 1;
  max-width: 1200px;
  margin: 0 auto;
  padding: var(--space-6);
  width: 100%;
}

/* ===== Footer ===== */
.app-footer {
  border-top: 1px solid var(--border-default);
  background: rgba(255, 255, 255, 0.6);
  backdrop-filter: blur(8px);
}

.footer-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: var(--space-4) var(--space-6);
  text-align: center;
}

.footer-text {
  font-size: var(--text-xs);
  color: var(--text-tertiary);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--space-1);
}

/* ===== Mobile Tab Bar ===== */
.mobile-tab-bar {
  display: none;
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: var(--z-sticky);
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(16px) saturate(180%);
  -webkit-backdrop-filter: blur(16px) saturate(180%);
  border-top: 1px solid var(--border-default);
  padding: var(--space-2) 0 calc(var(--space-2) + env(safe-area-inset-bottom, 0px));
}

.tab-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  padding: var(--space-1) 0;
  color: var(--text-tertiary);
  text-decoration: none;
  font-size: 10px;
  transition: all var(--transition-fast);
}

.tab-item.active {
  color: var(--color-primary);
}

.tab-label {
  font-size: 10px;
  font-weight: var(--font-medium);
}

/* ===== Responsive ===== */
@media (max-width: 768px) {
  .desktop-nav {
    display: none;
  }

  .desktop-only {
    display: none;
  }

  .mobile-tab-bar {
    display: flex;
  }

  .main-content {
    padding: var(--space-4);
    padding-bottom: calc(var(--space-4) + 70px);
  }

  .app-footer {
    display: none;
  }

  .nav-inner {
    padding: 0 var(--space-4);
    height: 56px;
  }
}
</style>

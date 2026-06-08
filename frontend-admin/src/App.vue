<template>
  <router-view v-slot="{ Component, route }">
    <transition name="page" mode="out-in">
      <component :is="Component" :key="route.path" />
    </transition>
  </router-view>
</template>

<script setup>
// 根组件 — 提供路由出口和页面切换动画
</script>

<style>
/* 保证所有弹窗、抽屉悬浮在最上方，避免被表格/布局遮挡 */
.el-overlay {
  z-index: 9998 !important;
}
.el-dialog__wrapper {
  z-index: 9998 !important;
}
.el-dialog {
  z-index: 9999 !important;
}
.el-drawer__wrapper {
  z-index: 9998 !important;
}
.el-drawer {
  z-index: 9999 !important;
}
.el-message-box__wrapper {
  z-index: 10000 !important;
}
/* 弹窗内的下拉框层级高于弹窗，避免被挡或显示在背景上 */
.vocab-dialog-select-popper,
.admin-dialog-select-popper {
  z-index: 10002 !important;
}
</style>

<style scoped>
.page-enter-active {
  animation: pageIn 0.4s cubic-bezier(0, 0, 0.2, 1) both;
}
.page-leave-active {
  animation: pageOut 0.15s cubic-bezier(0.4, 0, 1, 1) both;
}

@keyframes pageIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
@keyframes pageOut {
  from {
    opacity: 1;
  }
  to {
    opacity: 0;
  }
}
</style>

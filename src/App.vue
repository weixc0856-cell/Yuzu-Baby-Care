<script setup lang="ts">
import { onLaunch } from '@dcloudio/uni-app'
import { loadTheme } from '@/lib/themeService'

onLaunch(() => {
  loadTheme()
})
</script>

<template>
  <view class="app-root">
    <slot />
  </view>
</template>

<style>
@import '@/styles/tokens.css';
@import '@/styles/global.scss';

.app-root {
  min-height: 100vh;
  background: var(--background);
  color: var(--text-main);
  font-family: -apple-system, BlinkMacSystemFont, 'PingFang SC', 'Helvetica Neue', sans-serif;
  -webkit-font-smoothing: antialiased;
}
</style>

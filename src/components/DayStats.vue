<script setup lang="ts">
import type { DailyStats } from '@/types/babyCare'

const props = defineProps<{
  stats: DailyStats
}>()
</script>

<template>
  <view class="day-stats">
    <view class="stat-item">
      <text class="stat-value" style="color: var(--sky-primary-dark);">{{ stats.feedCount + stats.bottleCount }}</text>
      <text class="stat-label">喂奶</text>
    </view>
    <view class="stat-divider" />
    <view class="stat-item">
      <text class="stat-value" style="color: var(--lavender-medium);">{{ stats.diaperCount }}</text>
      <text class="stat-label">尿布</text>
    </view>
    <view class="stat-divider" />
    <view class="stat-item">
      <text class="stat-value" style="color: var(--sky-primary-medium);">{{ stats.sleepDuration.toFixed(1) }}</text>
      <text class="stat-label">睡眠(h)</text>
    </view>
    <view class="stat-divider" />
    <view class="stat-item">
      <text class="stat-value" style="color: var(--mood-amazed);">{{ stats.bottleAmount }}</text>
      <text class="stat-label">奶量(ml)</text>
    </view>
  </view>
</template>

<style scoped>
.day-stats {
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: space-around;
  background: var(--surface-container-lowest);
  border-radius: 32rpx;
  padding: 24rpx 16rpx;
  margin: 16rpx 40rpx;
  box-shadow: var(--shadow-sm);
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4rpx;
}

.stat-value {
  font-size: var(--font-h3);
  font-weight: 700;
}

.stat-label {
  font-size: var(--font-tiny);
  color: var(--text-muted);
}

.stat-divider {
  width: 1px;
  height: 40rpx;
  background: var(--border-gray);
}
</style>

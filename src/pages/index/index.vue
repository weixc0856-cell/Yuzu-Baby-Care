<script setup lang="ts">
import { ref, computed, onMounted, onShow } from 'vue'
import { BabyCareService } from '@/lib/babyCareService'
import { computeAge } from '@/types/babyCare'
import type { BabyCareRecord } from '@/types/babyCare'
import type { DailyStats } from '@/types/babyCare'
import QuickAdd from '@/components/QuickAdd.vue'
import DayStats from '@/components/DayStats.vue'
import TimelineItem from '@/components/TimelineItem.vue'

const babyName = ref('宝宝')
const babyAge = ref('')
const today = ref('')
const records = ref<BabyCareRecord[]>([])
const stats = ref<DailyStats>({
  feedCount: 0, bottleCount: 0, bottleAmount: 0,
  diaperCount: 0, sleepCount: 0, sleepDuration: 0,
  bathCount: 0, pumpCount: 0, medicineCount: 0,
})
const activeTab = ref<'timeline' | 'stats'>('timeline')

function refreshDate() {
  const d = new Date()
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const weekdays = ['日', '一', '二', '三', '四', '五', '六']
  today.value = `${y}年${m}月${day}日 周${weekdays[d.getDay()]}`
}

function refreshBabyInfo() {
  const info = BabyCareService.getBabyInfo()
  babyName.value = info.name || '宝宝'
  babyAge.value = info.birthDate ? computeAge(info.birthDate) : ''
}

function refreshRecords() {
  records.value = BabyCareService.getTodayRecords()
  stats.value = BabyCareService.getTodayStats()
}

function handleRecorded() {
  refreshRecords()
  uni.vibrateShort({ type: 'light' })
}

function handleDelete(id: string) {
  BabyCareService.delete(id)
  refreshRecords()
}

function goSettings() {
  uni.navigateTo({ url: '/pages/settings/settings' })
}

function goStats() {
  uni.navigateTo({ url: '/pages/stats/stats' })
}

onMounted(() => {
  refreshDate()
  refreshBabyInfo()
  refreshRecords()
})

onShow(() => {
  refreshBabyInfo()
  refreshRecords()
})
</script>

<template>
  <view class="page">
    <!-- Header -->
    <view class="header">
      <view class="header-left">
        <text class="header-greeting">Hi, {{ babyName }}</text>
        <text class="header-age">{{ babyAge }}</text>
      </view>
      <view class="header-right">
        <view class="header-btn press-dim" @tap="goStats">
          <text class="header-btn-icon">📊</text>
        </view>
        <view class="header-btn press-dim" @tap="goSettings">
          <text class="header-btn-icon">⚙️</text>
        </view>
      </view>
    </view>

    <!-- Date -->
    <text class="date-text">{{ today }}</text>

    <!-- Quick Add -->
    <view class="mt-base mb-base">
      <QuickAdd @recorded="handleRecorded" />
    </view>

    <!-- Today Stats -->
    <DayStats :stats="stats" />

    <!-- Tab: Timeline / Stats toggle -->
    <view class="section-tabs">
      <view
        class="section-tab"
        :class="{ active: activeTab === 'timeline' }"
        @tap="activeTab = 'timeline'"
      >
        <text>📋 时间线</text>
      </view>
      <view
        class="section-tab"
        :class="{ active: activeTab === 'stats' }"
        @tap="activeTab = 'stats'"
      >
        <text>📈 统计</text>
      </view>
    </view>

    <!-- Content -->
    <scroll-view class="content-scroll" scroll-y>
      <!-- Timeline -->
      <view v-if="activeTab === 'timeline'">
        <view v-if="records.length === 0" class="empty-state">
          <text class="empty-icon">📝</text>
          <text class="empty-text">今天还没有记录，点击上方按钮开始记录吧</text>
        </view>
        <view v-else class="timeline-container">
          <TimelineItem
            v-for="rec in records"
            :key="rec.id"
            :record="rec"
            @delete="handleDelete"
          />
        </view>
      </view>

      <!-- Quick Stats -->
      <view v-if="activeTab === 'stats'" class="stats-detail">
        <view class="stats-grid">
          <view class="stats-card" style="background: rgba(135,206,235,0.1);">
            <text class="stats-card-emoji">🍼</text>
            <text class="stats-card-value">{{ stats.feedCount + stats.bottleCount }}</text>
            <text class="stats-card-label">喂奶次数</text>
          </view>
          <view class="stats-card" style="background: rgba(221,160,221,0.1);">
            <text class="stats-card-emoji">🚽</text>
            <text class="stats-card-value">{{ stats.diaperCount }}</text>
            <text class="stats-card-label">换尿布</text>
          </view>
          <view class="stats-card" style="background: rgba(255,182,193,0.1);">
            <text class="stats-card-emoji">😴</text>
            <text class="stats-card-value">{{ stats.sleepDuration.toFixed(1) }}</text>
            <text class="stats-card-label">睡眠(h)</text>
          </view>
          <view class="stats-card" style="background: rgba(255,215,0,0.1);">
            <text class="stats-card-emoji">🧴</text>
            <text class="stats-card-value">{{ stats.bottleAmount }}</text>
            <text class="stats-card-label">总奶量(ml)</text>
          </view>
        </view>
      </view>

      <view style="height: 40rpx;" />
    </scroll-view>
  </view>
</template>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: var(--background);
}

.header {
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: space-between;
  padding: 40rpx 40rpx 0;
}

.header-left {
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.header-greeting {
  font-size: var(--font-h2);
  font-weight: 700;
  color: var(--text-main);
  letter-spacing: -0.3px;
}

.header-age {
  font-size: var(--font-caption);
  color: var(--text-muted);
}

.header-right {
  display: flex;
  flex-direction: row;
  gap: 16rpx;
}

.header-btn {
  width: 72rpx;
  height: 72rpx;
  border-radius: 50%;
  background: var(--surface-container-lowest);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: var(--shadow-sm);
}

.header-btn-icon {
  font-size: 32rpx;
}

.date-text {
  font-size: var(--font-caption);
  color: var(--text-muted);
  padding: 8rpx 40rpx 0;
}

.section-tabs {
  display: flex;
  flex-direction: row;
  gap: 0;
  padding: 16rpx 40rpx;
}

.section-tab {
  padding: 12rpx 28rpx;
  border-radius: 999px;
  font-size: var(--font-caption);
  color: var(--text-muted);
  background: var(--surface-container-low);
}

.section-tab.active {
  background: var(--sky-primary);
  color: white;
  font-weight: 600;
}

.content-scroll {
  flex: 1;
  overflow-y: auto;
}

.timeline-container {
  padding-top: 16rpx;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 120rpx 40rpx;
  gap: 16rpx;
}

.empty-icon {
  font-size: 80rpx;
}

.empty-text {
  font-size: var(--font-body);
  color: var(--text-placeholder);
  text-align: center;
}

.stats-detail {
  padding: 16rpx 40rpx;
}

.stats-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16rpx;
}

.stats-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 32rpx;
  border-radius: 28rpx;
  gap: 8rpx;
}

.stats-card-emoji {
  font-size: 48rpx;
}

.stats-card-value {
  font-size: var(--font-h1);
  font-weight: 700;
  color: var(--text-main);
}

.stats-card-label {
  font-size: var(--font-caption);
  color: var(--text-muted);
}
</style>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { BabyCareService } from '@/lib/babyCareService'
import { getRecordLabel, getRecordEmoji, computeDailyStats } from '@/types/babyCare'
import type { BabyCareRecord } from '@/types/babyCare'

const records = ref<BabyCareRecord[]>([])
const selectedDate = ref(new Date())
const viewMode = ref<'day' | 'week'>('day')

const dateStr = computed(() => {
  const d = selectedDate.value
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const weekdays = ['日', '一', '二', '三', '四', '五', '六']
  return `${y}年${m}月${day}日 周${weekdays[d.getDay()]}`
})

const currentRecords = computed(() => {
  const d = selectedDate.value
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const prefix = `${y}-${m}-${day}`
  return records.value.filter(r => r.startTime.startsWith(prefix))
    .sort((a, b) => new Date(b.startTime).getTime() - new Date(a.startTime).getTime())
})

const dailyStats = computed(() => computeDailyStats(currentRecords.value))

function loadMonth() {
  const d = selectedDate.value
  records.value = BabyCareService.getRecordsByMonth(d.getFullYear(), d.getMonth())
}

function prevDay() {
  const d = new Date(selectedDate.value)
  d.setDate(d.getDate() - 1)
  selectedDate.value = d
  loadMonth()
}

function nextDay() {
  const d = new Date(selectedDate.value)
  d.setDate(d.getDate() + 1)
  if (d <= new Date()) {
    selectedDate.value = d
    loadMonth()
  }
}

function isToday(): boolean {
  const d = selectedDate.value
  const now = new Date()
  return d.getFullYear() === now.getFullYear() && d.getMonth() === now.getMonth() && d.getDate() === now.getDate()
}

function goToday() {
  selectedDate.value = new Date()
  loadMonth()
}

function formatTime(iso: string): string {
  const d = new Date(iso)
  return `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
}

function getItemDetail(r: BabyCareRecord): string {
  const parts: string[] = []
  if (r.amount) parts.push(`${r.amount}ml`)
  if (r.diaperType) parts.push(r.diaperType)
  if (r.note) parts.push(r.note)
  return parts.join(' · ')
}

onMounted(() => {
  loadMonth()
})
</script>

<template>
  <view class="page">
    <!-- NavBar -->
    <view class="navbar">
      <view class="nav-btn press-scale" @tap="uni.navigateBack()">
        <text class="nav-back">‹</text>
      </view>
      <text class="nav-title">历史记录</text>
      <view v-if="!isToday()" class="nav-btn press-scale" @tap="goToday">
        <text class="nav-today">今天</text>
      </view>
      <view v-else class="nav-placeholder" />
    </view>

    <!-- Date Picker -->
    <view class="date-nav">
      <view class="date-arrow press-dim" @tap="prevDay">‹</view>
      <text class="date-label">{{ dateStr }}</text>
      <view class="date-arrow press-dim" @tap="nextDay" :style="{ opacity: isToday() ? 0.3 : 1 }">›</view>
    </view>

    <scroll-view class="content" scroll-y>
      <!-- Stats Cards -->
      <view class="stats-grid">
        <view class="mini-stat" style="background: rgba(135,206,235,0.1);">
          <text class="mini-stat-value">{{ dailyStats.feedCount + dailyStats.bottleCount }}</text>
          <text class="mini-stat-label">🍼 喂奶</text>
        </view>
        <view class="mini-stat" style="background: rgba(221,160,221,0.1);">
          <text class="mini-stat-value">{{ dailyStats.diaperCount }}</text>
          <text class="mini-stat-label">🚽 尿布</text>
        </view>
        <view class="mini-stat" style="background: rgba(255,182,193,0.1);">
          <text class="mini-stat-value">{{ dailyStats.sleepDuration.toFixed(1) }}</text>
          <text class="mini-stat-label">😴 睡眠(h)</text>
        </view>
        <view class="mini-stat" style="background: rgba(255,215,0,0.1);">
          <text class="mini-stat-value">{{ dailyStats.bottleAmount }}</text>
          <text class="mini-stat-label">🧴 奶量(ml)</text>
        </view>
      </view>

      <!-- Records List -->
      <view class="records-section">
        <text class="records-count">共 {{ currentRecords.length }} 条记录</text>
        <view v-if="currentRecords.length === 0" class="empty-state">
          <text class="empty-text">这一天没有记录</text>
        </view>
        <view v-else class="records-list">
          <view
            v-for="r in currentRecords"
            :key="r.id"
            class="record-item"
            @tap="uni.navigateTo({ url: `/pages/record/record?id=${r.id}` })"
          >
            <text class="record-emoji">{{ getRecordEmoji(r.type) }}</text>
            <view class="record-info">
              <text class="record-type">{{ getRecordLabel(r.type) }}</text>
              <text v-if="getItemDetail(r)" class="record-detail">{{ getItemDetail(r) }}</text>
            </view>
            <text class="record-time">{{ formatTime(r.startTime) }}</text>
          </view>
        </view>
      </view>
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

.navbar {
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: space-between;
  padding: 80rpx 40rpx 20rpx;
}

.nav-btn {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
  background: var(--surface-container-lowest);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: var(--shadow-sm);
}

.nav-back { font-size: 36rpx; font-weight: 600; color: var(--text-main); }
.nav-today { font-size: 22rpx; font-weight: 500; color: var(--sky-primary-medium); }
.nav-title { font-size: var(--font-h4); font-weight: 600; color: var(--text-main); }
.nav-placeholder { width: 64rpx; }

.date-nav {
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: center;
  gap: 32rpx;
  padding: 16rpx 40rpx;
}

.date-arrow {
  font-size: 40rpx;
  color: var(--sky-primary-medium);
  font-weight: 300;
  padding: 8rpx;
}

.date-label {
  font-size: var(--font-body-lg);
  font-weight: 600;
  color: var(--text-main);
  min-width: 300rpx;
  text-align: center;
}

.content {
  flex: 1;
  overflow-y: auto;
}

.stats-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16rpx;
  padding: 0 40rpx;
}

.mini-stat {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 24rpx;
  border-radius: 24rpx;
  gap: 8rpx;
}

.mini-stat-value {
  font-size: var(--font-h2);
  font-weight: 700;
  color: var(--text-main);
}

.mini-stat-label {
  font-size: var(--font-caption);
  color: var(--text-muted);
}

.records-section {
  padding: 24rpx 40rpx;
}

.records-count {
  font-size: var(--font-caption);
  color: var(--text-muted);
  margin-bottom: 12rpx;
  display: block;
}

.empty-state {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 80rpx;
}

.empty-text {
  font-size: var(--font-body);
  color: var(--text-placeholder);
}

.records-list {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.record-item {
  display: flex;
  flex-direction: row;
  align-items: center;
  padding: 24rpx;
  background: var(--surface-container-lowest);
  border-radius: 20rpx;
  box-shadow: var(--shadow-sm);
  gap: 16rpx;
}

.record-emoji { font-size: 32rpx; }
.record-info { flex: 1; display: flex; flex-direction: column; gap: 4rpx; }
.record-type { font-size: var(--font-body); font-weight: 600; color: var(--text-main); }
.record-detail { font-size: var(--font-caption); color: var(--text-muted); }
.record-time { font-size: var(--font-caption); color: var(--text-placeholder); }
</style>

<script setup lang="ts">
import type { BabyCareRecord } from '@/types/babyCare'
import { getRecordLabel, getRecordEmoji } from '@/types/babyCare'

const props = defineProps<{
  record: BabyCareRecord
}>()

const emit = defineEmits<{
  (e: 'delete', id: string): void
}>()

function formatTime(iso: string): string {
  const d = new Date(iso)
  const h = String(d.getHours()).padStart(2, '0')
  const m = String(d.getMinutes()).padStart(2, '0')
  return `${h}:${m}`
}

function getDetail(): string {
  const r = props.record
  const parts: string[] = []
  if (r.amount) parts.push(`${r.amount}ml`)
  if (r.diaperType) {
    const map: Record<string, string> = { wet: '💦 湿', soiled: '💩 便便', both: '💦💩 都有' }
    parts.push(map[r.diaperType] || r.diaperType)
  }
  if (r.side) {
    const map: Record<string, string> = { left: '左侧', right: '右侧', both: '两侧' }
    parts.push(map[r.side])
  }
  if (r.endTime) {
    const dur = ((new Date(r.endTime).getTime() - new Date(r.startTime).getTime()) / (1000 * 60)).toFixed(0)
    parts.push(`${dur}分钟`)
  }
  if (r.note) parts.push(r.note)
  return parts.join(' · ') || ''
}

function handleLongPress() {
  uni.showModal({
    title: '删除记录',
    content: '确定要删除这条记录吗？',
    success: (res) => {
      if (res.confirm) emit('delete', props.record.id)
    },
  })
}
</script>

<template>
  <view class="timeline-item" @longpress="handleLongPress">
    <view class="tl-time">
      <text class="tl-time-text">{{ formatTime(record.startTime) }}</text>
    </view>
    <view class="tl-dot" />
    <view class="tl-line" />
    <view class="tl-card press-scale" @tap="uni.navigateTo({ url: `/pages/record/record?id=${record.id}` })">
      <text class="tl-emoji">{{ getRecordEmoji(record.type) }}</text>
      <view class="tl-info">
        <text class="tl-type">{{ getRecordLabel(record.type) }}</text>
        <text v-if="getDetail()" class="tl-detail">{{ getDetail() }}</text>
      </view>
      <text class="tl-arrow">›</text>
    </view>
  </view>
</template>

<style scoped>
.timeline-item {
  display: flex;
  flex-direction: row;
  align-items: flex-start;
  padding: 0 40rpx;
  position: relative;
  min-height: 100rpx;
}

.tl-time {
  width: 100rpx;
  padding-top: 12rpx;
  flex-shrink: 0;
}

.tl-time-text {
  font-size: var(--font-caption);
  color: var(--text-muted);
  font-weight: 500;
}

.tl-dot {
  width: 16rpx;
  height: 16rpx;
  border-radius: 50%;
  background: var(--sky-primary);
  margin: 18rpx 16rpx 0 0;
  flex-shrink: 0;
  z-index: 1;
}

.tl-line {
  position: absolute;
  left: 156rpx;
  top: 34rpx;
  bottom: 0;
  width: 2px;
  background: var(--border-gray);
}

.timeline-item:last-child .tl-line {
  display: none;
}

.tl-card {
  flex: 1;
  display: flex;
  flex-direction: row;
  align-items: center;
  background: var(--surface-container-lowest);
  border-radius: 20rpx;
  padding: 20rpx 24rpx;
  margin-bottom: 16rpx;
  box-shadow: var(--shadow-sm);
  gap: 16rpx;
}

.tl-emoji {
  font-size: 36rpx;
}

.tl-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.tl-type {
  font-size: var(--font-body);
  font-weight: 600;
  color: var(--text-main);
}

.tl-detail {
  font-size: var(--font-caption);
  color: var(--text-muted);
}

.tl-arrow {
  font-size: 28rpx;
  color: var(--text-placeholder);
}
</style>

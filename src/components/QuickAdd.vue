<script setup lang="ts">
import type { RecordType } from '@/types/babyCare'
import { getRecordLabel, getRecordEmoji } from '@/types/babyCare'
import { BabyCareService } from '@/lib/babyCareService'

const emit = defineEmits<{
  (e: 'recorded'): void
}>()

interface QuickAction {
  type: RecordType
  needConfirm: boolean
}

const actions: QuickAction[] = [
  { type: 'feed', needConfirm: false },
  { type: 'bottle', needConfirm: false },
  { type: 'diaper', needConfirm: true },
  { type: 'sleep', needConfirm: false },
  { type: 'bath', needConfirm: false },
  { type: 'note', needConfirm: false },
]

const typeColors: Record<string, string> = {
  feed: 'var(--mood-happy)',
  bottle: 'var(--mood-happy)',
  diaper: 'var(--mood-touched)',
  sleep: 'var(--mood-tired)',
  bath: 'var(--mood-amazed)',
  note: 'var(--mood-normal)',
}

function handleQuickTap(action: QuickAction) {
  if (action.needConfirm) {
    uni.showActionSheet({
      itemList: ['💦 湿了', '💩 便便', '💦💩 都有'],
      success: (res) => {
        const diaperTypes = ['wet', 'soiled', 'both'] as const
        BabyCareService.create({
          type: 'diaper',
          diaperType: diaperTypes[res.tapIndex],
        })
        emit('recorded')
      },
    })
    return
  }
  BabyCareService.create({ type: action.type })
  emit('recorded')
}
</script>

<template>
  <view class="quick-add-grid">
    <view
      v-for="action in actions"
      :key="action.type"
      class="quick-add-btn press-scale"
      :style="{ background: typeColors[action.type] || 'var(--surface-container-lowest)' }"
      @tap="handleQuickTap(action)"
    >
      <text class="q-btn-emoji">{{ getRecordEmoji(action.type) }}</text>
      <text class="q-btn-label">{{ getRecordLabel(action.type) }}</text>
    </view>
  </view>
</template>

<style scoped>
.quick-add-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
  padding: 0 40rpx;
}

.quick-add-btn {
  width: calc((100% - 32rpx) / 3);
  aspect-ratio: 1;
  border-radius: 28rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  box-shadow: var(--shadow-sm);
}

.q-btn-emoji {
  font-size: 48rpx;
}

.q-btn-label {
  font-size: var(--font-caption);
  color: var(--text-main);
  font-weight: 500;
}
</style>

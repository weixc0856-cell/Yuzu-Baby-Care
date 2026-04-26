<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { BabyCareService } from '@/lib/babyCareService'
import { getRecordLabel, getRecordEmoji } from '@/types/babyCare'
import type { BabyCareRecord, RecordType } from '@/types/babyCare'

const isNew = ref(true)
const record = ref<BabyCareRecord | null>(null)
const recordId = ref('')

const editType = ref<RecordType>('feed')
const editTime = ref('')
const editNote = ref('')
const editAmount = ref<number | null>(null)
const editDiaperType = ref<string>('')
const editSide = ref<string>('')

const typeOptions: { type: RecordType; emoji: string; label: string }[] = [
  { type: 'feed', emoji: '🍼', label: '母乳' },
  { type: 'bottle', emoji: '🧴', label: '奶瓶' },
  { type: 'diaper', emoji: '🚽', label: '尿布' },
  { type: 'sleep', emoji: '😴', label: '睡觉' },
  { type: 'bath', emoji: '🛁', label: '洗澡' },
  { type: 'pump', emoji: '⚡', label: '吸奶' },
  { type: 'medicine', emoji: '💊', label: '喂药' },
  { type: 'note', emoji: '📝', label: '备忘' },
]

onLoad((query) => {
  if (query?.id) {
    recordId.value = query.id
    const found = BabyCareService.getById(query.id)
    if (found) {
      isNew.value = false
      record.value = found
      editType.value = found.type
      editTime.value = found.startTime
      editNote.value = found.note || ''
      editAmount.value = found.amount || null
      editDiaperType.value = found.diaperType || ''
      editSide.value = found.side || ''
    }
  }
  if (!editTime.value) {
    editTime.value = new Date().toISOString()
  }
})

function formatDateTime(iso: string): string {
  const d = new Date(iso)
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const h = String(d.getHours()).padStart(2, '0')
  const min = String(d.getMinutes()).padStart(2, '0')
  return `${y}-${m}-${day} ${h}:${min}`
}

function pickTime() {
  const d = new Date(editTime.value)
  const dateStr = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
  uni.showActionSheet({
    itemList: ['修改日期', '修改时间'],
    success: (res) => {
      if (res.tapIndex === 0) {
        uni.showModal({
          title: '设置日期',
          content: '当前: ' + dateStr,
          editable: true,
          success: (r) => {
            if (r.confirm && r.content) {
              const newDate = new Date(editTime.value)
              const parts = r.content.split('-')
              if (parts.length === 3) {
                newDate.setFullYear(parseInt(parts[0]), parseInt(parts[1]) - 1, parseInt(parts[2]))
                editTime.value = newDate.toISOString()
              }
            }
          },
        })
      } else {
        uni.showModal({
          title: '设置时间',
          content: '格式: HH:MM',
          editable: true,
          success: (r) => {
            if (r.confirm && r.content) {
              const parts = r.content.split(':')
              if (parts.length === 2) {
                const newDate = new Date(editTime.value)
                newDate.setHours(parseInt(parts[0]), parseInt(parts[1]))
                editTime.value = newDate.toISOString()
              }
            }
          },
        })
      }
    },
  })
}

function save() {
  if (isNew.value) {
    BabyCareService.create({
      type: editType.value,
      startTime: editTime.value,
      note: editNote.value || undefined,
      amount: editAmount.value || undefined,
      diaperType: (editDiaperType.value as any) || undefined,
      side: (editSide.value as any) || undefined,
    })
  } else {
    BabyCareService.update(recordId.value, {
      type: editType.value,
      startTime: editTime.value,
      note: editNote.value || undefined,
      amount: editAmount.value || undefined,
      diaperType: (editDiaperType.value as any) || undefined,
      side: (editSide.value as any) || undefined,
    })
  }
  uni.navigateBack()
}

function deleteRecord() {
  uni.showModal({
    title: '删除记录',
    content: '确定要删除这条记录吗？',
    success: (res) => {
      if (res.confirm) {
        BabyCareService.delete(recordId.value)
        uni.navigateBack()
      }
    },
  })
}
</script>

<template>
  <view class="page">
    <!-- Custom NavBar -->
    <view class="navbar">
      <view class="nav-btn press-scale" @tap="uni.navigateBack()">
        <text class="nav-back">‹</text>
      </view>
      <text class="nav-title">{{ isNew ? '新增记录' : '编辑记录' }}</text>
      <view class="nav-placeholder" />
    </view>

    <scroll-view class="content" scroll-y>
      <!-- Type Selector -->
      <view class="section">
        <text class="section-title">记录类型</text>
        <view class="type-grid">
          <view
            v-for="opt in typeOptions"
            :key="opt.type"
            class="type-btn press-scale"
            :class="{ selected: editType === opt.type }"
            @tap="editType = opt.type"
          >
            <text class="type-emoji">{{ opt.emoji }}</text>
            <text class="type-label">{{ opt.label }}</text>
          </view>
        </view>
      </view>

      <!-- Time -->
      <view class="section">
        <text class="section-title">时间</text>
        <view class="time-display press-dim" @tap="pickTime">
          <text>{{ formatDateTime(editTime) }}</text>
          <text class="edit-hint">修改</text>
        </view>
      </view>

      <!-- Amount (for bottle/pump/feed) -->
      <view v-if="editType === 'bottle' || editType === 'pump'" class="section">
        <text class="section-title">奶量 (ml)</text>
        <view class="amount-row">
          <input
            v-model="editAmount"
            class="amount-input"
            type="number"
            placeholder="输入奶量"
            placeholder-style="color: var(--text-placeholder)"
          />
          <text class="amount-unit">ml</text>
        </view>
      </view>

      <!-- Diaper Type -->
      <view v-if="editType === 'diaper'" class="section">
        <text class="section-title">尿布类型</text>
        <view class="diaper-options">
          <view
            class="diaper-btn press-scale"
            :class="{ selected: editDiaperType === 'wet' }"
            @tap="editDiaperType = 'wet'"
          >💦 湿了</view>
          <view
            class="diaper-btn press-scale"
            :class="{ selected: editDiaperType === 'soiled' }"
            @tap="editDiaperType = 'soiled'"
          >💩 便便</view>
          <view
            class="diaper-btn press-scale"
            :class="{ selected: editDiaperType === 'both' }"
            @tap="editDiaperType = 'both'"
          >💦💩 都有</view>
        </view>
      </view>

      <!-- Notes -->
      <view class="section">
        <text class="section-title">备注</text>
        <textarea
          v-model="editNote"
          class="note-input"
          placeholder="添加备注..."
          placeholder-style="color: var(--text-placeholder)"
          maxlength="500"
        />
      </view>

      <!-- Delete (edit mode only) -->
      <view v-if="!isNew" class="section">
        <view class="delete-btn press-dim" @tap="deleteRecord">
          <text>🗑️ 删除这条记录</text>
        </view>
      </view>

      <view style="height: 80rpx;" />
    </scroll-view>

    <!-- Save Button -->
    <view class="bottom-bar">
      <view class="save-btn btn-primary" @tap="save">
        <text>{{ isNew ? '✨ 保存记录' : '💾 更新记录' }}</text>
      </view>
    </view>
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

.nav-back {
  font-size: 36rpx;
  font-weight: 600;
  color: var(--text-main);
}

.nav-title {
  font-size: var(--font-h4);
  font-weight: 600;
  color: var(--text-main);
}

.nav-placeholder {
  width: 64rpx;
}

.content {
  flex: 1;
  overflow-y: auto;
}

.section {
  padding: 0 40rpx;
  margin-top: 24rpx;
}

.section-title {
  font-size: var(--font-body-lg);
  font-weight: 600;
  color: var(--text-main);
  margin-bottom: 12rpx;
  display: block;
}

.type-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12rpx;
}

.type-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 20rpx 8rpx;
  border-radius: 20rpx;
  background: var(--surface-container-lowest);
  box-shadow: var(--shadow-sm);
  gap: 8rpx;
}

.type-btn.selected {
  background: var(--sky-primary);
  color: white;
}

.type-emoji {
  font-size: 36rpx;
}

.type-label {
  font-size: var(--font-tiny);
  font-weight: 500;
}

.time-display {
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx;
  background: var(--surface-container-lowest);
  border-radius: 20rpx;
  box-shadow: var(--shadow-sm);
  font-size: var(--font-body);
  color: var(--text-main);
}

.edit-hint {
  font-size: var(--font-caption);
  color: var(--sky-primary-medium);
  font-weight: 500;
}

.amount-row {
  display: flex;
  flex-direction: row;
  align-items: center;
  gap: 16rpx;
}

.amount-input {
  flex: 1;
  padding: 24rpx;
  background: var(--surface-container-lowest);
  border-radius: 20rpx;
  box-shadow: var(--shadow-sm);
  font-size: var(--font-h2);
  font-weight: 600;
  color: var(--text-main);
}

.amount-unit {
  font-size: var(--font-body);
  color: var(--text-muted);
}

.diaper-options {
  display: flex;
  flex-direction: row;
  gap: 12rpx;
}

.diaper-btn {
  flex: 1;
  padding: 24rpx 12rpx;
  border-radius: 20rpx;
  background: var(--surface-container-lowest);
  box-shadow: var(--shadow-sm);
  text-align: center;
  font-size: var(--font-body);
  font-weight: 500;
}

.diaper-btn.selected {
  background: var(--lavender-light);
  color: white;
}

.note-input {
  width: 100%;
  min-height: 160rpx;
  padding: 24rpx;
  background: var(--surface-container-lowest);
  border-radius: 20rpx;
  box-shadow: var(--shadow-sm);
  font-size: var(--font-body);
  color: var(--text-main);
  line-height: 1.6;
}

.delete-btn {
  padding: 24rpx;
  border-radius: 20rpx;
  background: var(--error-container);
  text-align: center;
  font-size: var(--font-body);
  color: var(--on-error-container);
  font-weight: 500;
}

.bottom-bar {
  padding: 16rpx 40rpx;
  padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
}

.save-btn {
  padding: 28rpx;
  font-size: var(--font-body-lg);
}
</style>

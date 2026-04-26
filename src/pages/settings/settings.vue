<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { BabyCareService } from '@/lib/babyCareService'
import { getTheme, setTheme } from '@/lib/themeService'
import type { BabyInfo } from '@/types/babyCare'

const babyName = ref('')
const babyBirthDate = ref('')
const isDark = ref(false)

onMounted(() => {
  const info = BabyCareService.getBabyInfo()
  babyName.value = info.name
  babyBirthDate.value = info.birthDate
  isDark.value = getTheme() === 'dark'
})

function saveBabyInfo() {
  const info: BabyInfo = {
    name: babyName.value || '宝宝',
    birthDate: babyBirthDate.value,
  }
  BabyCareService.saveBabyInfo(info)
  uni.showToast({ title: '已保存', icon: 'success' })
}

function toggleTheme() {
  isDark.value = !isDark.value
  setTheme(isDark.value ? 'dark' : 'light')
}

function confirmClear() {
  uni.showModal({
    title: '清空数据',
    content: '确定要清空所有记录吗？此操作不可恢复！',
    confirmText: '清空',
    confirmColor: '#F44336',
    success: (res) => {
      if (res.confirm) {
        BabyCareService.clearAll()
        uni.showToast({ title: '已清空', icon: 'success' })
        babyName.value = '宝宝'
        babyBirthDate.value = ''
      }
    },
  })
}

function exportData() {
  const data = BabyCareService.exportData()
  try {
    uni.setClipboardData({
      data: data,
      success: () => {
        uni.showToast({ title: '已复制到剪贴板', icon: 'success' })
      },
    })
  } catch {
    uni.showToast({ title: '导出失败', icon: 'none' })
  }
}
</script>

<template>
  <view class="page">
    <!-- NavBar -->
    <view class="navbar">
      <view class="nav-btn press-scale" @tap="uni.navigateBack()">
        <text class="nav-back">‹</text>
      </view>
      <text class="nav-title">设置</text>
      <view class="nav-placeholder" />
    </view>

    <scroll-view class="content" scroll-y>
      <!-- Baby Info -->
      <view class="section">
        <text class="section-title">👶 宝宝信息</text>
        <view class="info-card">
          <view class="info-row">
            <text class="info-label">称呼</text>
            <input
              v-model="babyName"
              class="info-input"
              placeholder="输入宝宝称呼"
              placeholder-style="color: var(--text-placeholder)"
              @blur="saveBabyInfo"
            />
          </view>
          <view class="info-divider" />
          <view class="info-row">
            <text class="info-label">出生日期</text>
            <picker
              mode="date"
              :value="babyBirthDate"
              @change="(e: any) => { babyBirthDate = e.detail.value; saveBabyInfo() }"
            >
              <text class="info-value" :class="{ placeholder: !babyBirthDate }">
                {{ babyBirthDate || '点击选择' }}
              </text>
            </picker>
          </view>
        </view>
      </view>

      <!-- Appearance -->
      <view class="section">
        <text class="section-title">🎨 外观</text>
        <view class="info-card">
          <view class="info-row" @tap="toggleTheme">
            <text class="info-label">{{ isDark ? '🌙' : '☀️' }} 深色模式</text>
            <view class="toggle" :class="{ active: isDark }">
              <view class="toggle-knob" />
            </view>
          </view>
        </view>
      </view>

      <!-- Data -->
      <view class="section">
        <text class="section-title">💾 数据管理</text>
        <view class="info-card">
          <view class="info-row press-dim" @tap="exportData">
            <text class="info-label">📤 导出数据</text>
            <text class="info-arrow">›</text>
          </view>
          <view class="info-divider" />
          <view class="info-row press-dim" @tap="confirmClear">
            <text class="info-label" style="color: var(--danger);">🗑️ 清空所有数据</text>
            <text class="info-arrow">›</text>
          </view>
        </view>
      </view>

      <!-- About -->
      <view class="section">
        <text class="section-title">ℹ️ 关于</text>
        <view class="info-card">
          <view class="info-row">
            <text class="info-label">柚子宝宝</text>
            <text class="info-value">v1.0.0</text>
          </view>
          <view class="info-divider" />
          <view class="info-row">
            <text class="info-label">数据存储</text>
            <text class="info-value">仅本地</text>
          </view>
        </view>
      </view>

      <view style="height: 80rpx;" />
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
.nav-title { font-size: var(--font-h4); font-weight: 600; color: var(--text-main); }
.nav-placeholder { width: 64rpx; }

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

.info-card {
  background: var(--surface-container-lowest);
  border-radius: 24rpx;
  box-shadow: var(--shadow-sm);
  overflow: hidden;
}

.info-row {
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: space-between;
  padding: 28rpx 24rpx;
  min-height: 48rpx;
}

.info-label {
  font-size: var(--font-body);
  color: var(--text-main);
  font-weight: 500;
}

.info-input {
  font-size: var(--font-body);
  color: var(--text-main);
  text-align: right;
  flex: 1;
  max-width: 300rpx;
}

.info-value {
  font-size: var(--font-body);
  color: var(--text-muted);
}

.info-value.placeholder {
  color: var(--text-placeholder);
}

.info-arrow {
  font-size: 28rpx;
  color: var(--text-placeholder);
}

.info-divider {
  height: 1px;
  background: var(--border-gray);
  margin: 0 24rpx;
}

.toggle {
  width: 96rpx;
  height: 48rpx;
  border-radius: 24rpx;
  background: var(--surface-container);
  position: relative;
  transition: background 0.2s;
}

.toggle.active {
  background: var(--sky-primary);
}

.toggle-knob {
  width: 40rpx;
  height: 40rpx;
  border-radius: 50%;
  background: white;
  position: absolute;
  top: 4rpx;
  left: 4rpx;
  transition: transform 0.2s;
  box-shadow: 0 1px 3px rgba(0,0,0,0.2);
}

.toggle.active .toggle-knob {
  transform: translateX(48rpx);
}
</style>

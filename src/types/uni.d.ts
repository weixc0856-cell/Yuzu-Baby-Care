declare var uni: {
  getStorageSync(key: string): string | null
  setStorageSync(key: string, value: string): void
  removeStorageSync(key: string): void
  navigateTo(options: { url: string }): void
  navigateBack(options?: { delta?: number }): void
  redirectTo(options: { url: string }): void
  switchTab(options: { url: string }): void
  showToast(options: { title: string; icon?: 'success' | 'error' | 'none'; duration?: number }): void
  showModal(options: {
    title: string
    content: string
    showCancel?: boolean
    confirmText?: string
    cancelText?: string
    editable?: boolean
    confirmColor?: string
    success?: (res: { confirm: boolean; content?: string }) => void
  }): void
  showActionSheet(options: { itemList: string[]; success?: (res: { tapIndex: number }) => void }): void
  setClipboardData(options: { data: string; success?: () => void }): void
  vibrateShort(options?: { type?: 'light' | 'medium' | 'heavy' }): void
  getMenuButtonBoundingClientRect(): { top: number; bottom: number; height: number; width: number } | null
}

declare module '@dcloudio/uni-app' {
  export const onLaunch: (callback: () => void) => void
  export const onShow: (callback: () => void) => void
  export const onHide: (callback: () => void) => void
  export const onLoad: (callback: (query?: Record<string, string>) => void) => void
}

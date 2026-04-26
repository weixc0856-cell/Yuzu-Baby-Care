export class StorageService {
  static get<T>(key: string): T | null {
    try {
      const raw = uni.getStorageSync(key)
      if (raw === null || raw === undefined) return null
      // uni-app App Plus 模式下可能已自动解析，直接返回
      if (typeof raw !== 'string') return raw as T
      return JSON.parse(raw) as T
    } catch {
      return null
    }
  }

  static set<T>(key: string, value: T): void {
    uni.setStorageSync(key, JSON.stringify(value))
  }

  static remove(key: string): void {
    uni.removeStorageSync(key)
  }
}

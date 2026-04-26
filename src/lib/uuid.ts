/**
 * UUID v4 生成函数
 *
 * 生成符合 RFC 4122 v4 标准的 UUID。
 * 纯 JS 实现，无外部依赖。
 */

export function generateId(): string {
  return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, (c) => {
    const r = (Math.random() * 16) | 0
    const v = c === 'x' ? r : (r & 0x3) | 0x8
    return v.toString(16)
  })
}

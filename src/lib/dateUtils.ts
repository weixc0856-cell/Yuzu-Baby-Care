/**
 * 日期工具函数 — 日历/日期计算
 */

/** 月份名称（中文） */
export const MONTH_NAMES = [
  '一月', '二月', '三月', '四月', '五月', '六月',
  '七月', '八月', '九月', '十月', '十一月', '十二月',
]

/** 星期名称（中文） */
export const WEEKDAY_NAMES = ['日', '一', '二', '三', '四', '五', '六']

/** 星期名称（完整） */
export const WEEKDAY_FULL_NAMES = [
  '周日', '周一', '周二', '周三', '周四', '周五', '周六',
]

/**
 * 获取某个月的天数
 */
export function getDaysInMonth(year: number, month: number): number {
  return new Date(year, month, 0).getDate()
}

/**
 * 获取某个月第一天是星期几（0=周日, 1=周一, ...）
 */
export function getFirstDayOfMonth(year: number, month: number): number {
  return new Date(year, month - 1, 1).getDay()
}

/**
 * 获取某个月的日历数据
 * 返回 { date, dayOfMonth, isCurrentMonth, isToday }[]
 * 包含前后补齐的日期（让日历显示完整网格）
 */
export interface CalendarDay {
  date: string       // ISO date: "2026-04-15"
  dayOfMonth: number // 1-31
  isCurrentMonth: boolean
  isToday: boolean
}

export function getCalendarDays(year: number, month: number): CalendarDay[] {
  const days: CalendarDay[] = []
  const totalDays = getDaysInMonth(year, month)
  const firstDay = getFirstDayOfMonth(year, month)
  const todayStr = new Date().toISOString().slice(0, 10)

  // 上月补齐
  const prevMonth = month === 1 ? 12 : month - 1
  const prevYear = month === 1 ? year - 1 : year
  const prevMonthDays = getDaysInMonth(prevYear, prevMonth)

  for (let i = firstDay - 1; i >= 0; i--) {
    const day = prevMonthDays - i
    const dateStr = `${prevYear}-${String(prevMonth).padStart(2, '0')}-${String(day).padStart(2, '0')}`
    days.push({
      date: dateStr,
      dayOfMonth: day,
      isCurrentMonth: false,
      isToday: dateStr === todayStr,
    })
  }

  // 本月
  for (let d = 1; d <= totalDays; d++) {
    const dateStr = `${year}-${String(month).padStart(2, '0')}-${String(d).padStart(2, '0')}`
    days.push({
      date: dateStr,
      dayOfMonth: d,
      isCurrentMonth: true,
      isToday: dateStr === todayStr,
    })
  }

  // 下月补齐（填满 6 行 x 7 列 = 42 格）
  const remaining = 42 - days.length
  const nextMonth = month === 12 ? 1 : month + 1
  const nextYear = month === 12 ? year + 1 : year

  for (let d = 1; d <= remaining; d++) {
    const dateStr = `${nextYear}-${String(nextMonth).padStart(2, '0')}-${String(d).padStart(2, '0')}`
    days.push({
      date: dateStr,
      dayOfMonth: d,
      isCurrentMonth: false,
      isToday: dateStr === todayStr,
    })
  }

  return days
}

/**
 * 格式化日期为显示字符串: "2026年4月24日"
 */
export function formatDate(dateStr: string): string {
  const parts = dateStr.split('-')
  if (parts.length !== 3) return dateStr
  return `${parts[0]}年${parseInt(parts[1])}月${parseInt(parts[2])}日`
}

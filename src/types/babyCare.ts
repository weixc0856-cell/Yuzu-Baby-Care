export type RecordType = 'feed' | 'bottle' | 'diaper' | 'sleep' | 'bath' | 'pump' | 'medicine' | 'note'

export type DiaperType = 'wet' | 'soiled' | 'both'
export type FeedSide = 'left' | 'right' | 'both'

export interface BabyCareRecord {
  id: string
  type: RecordType
  startTime: string
  endTime?: string
  note?: string
  amount?: number
  diaperType?: DiaperType
  side?: FeedSide
  createdAt: string
  updatedAt: string
}

export interface CreateRecordInput {
  type: RecordType
  startTime?: string
  endTime?: string
  note?: string
  amount?: number
  diaperType?: DiaperType
  side?: FeedSide
}

export interface BabyInfo {
  name: string
  birthDate: string
}

export interface DailyStats {
  feedCount: number
  bottleCount: number
  bottleAmount: number
  diaperCount: number
  sleepCount: number
  sleepDuration: number
  bathCount: number
  pumpCount: number
  medicineCount: number
}

export const RECORD_LABELS: Record<RecordType, string> = {
  feed: '母乳',
  bottle: '奶瓶',
  diaper: '尿布',
  sleep: '睡觉',
  bath: '洗澡',
  pump: '吸奶',
  medicine: '喂药',
  note: '备忘',
}

export const RECORD_EMOJIS: Record<RecordType, string> = {
  feed: '🍼',
  bottle: '🍼',
  diaper: '🚽',
  sleep: '😴',
  bath: '🛁',
  pump: '⚡',
  medicine: '💊',
  note: '📝',
}

export const RECORD_UNITS: Record<RecordType, string> = {
  feed: 'min',
  bottle: 'ml',
  diaper: '',
  sleep: 'h',
  bath: 'min',
  pump: 'ml',
  medicine: '',
  note: '',
}

export const DEFAULT_BABY_NAME = '宝宝'

export function getRecordLabel(type: RecordType): string {
  return RECORD_LABELS[type] || type
}

export function getRecordEmoji(type: RecordType): string {
  return RECORD_EMOJIS[type] || '📌'
}

export function getDefaultBabyInfo(): BabyInfo {
  return { name: DEFAULT_BABY_NAME, birthDate: '' }
}

export function computeAge(birthDate: string): string {
  if (!birthDate) return ''
  const birth = new Date(birthDate)
  const now = new Date()
  const diffMs = now.getTime() - birth.getTime()
  const diffDays = Math.floor(diffMs / (1000 * 60 * 60 * 24))
  if (diffDays < 30) return `${diffDays} 天`
  const months = Math.floor(diffDays / 30)
  const days = diffDays % 30
  if (months < 12) return `${months} 个月 ${days} 天`
  const years = Math.floor(months / 12)
  const remMonths = months % 12
  return `${years} 岁 ${remMonths} 个月`
}

export function computeDailyStats(records: BabyCareRecord[]): DailyStats {
  const stats: DailyStats = {
    feedCount: 0,
    bottleCount: 0,
    bottleAmount: 0,
    diaperCount: 0,
    sleepCount: 0,
    sleepDuration: 0,
    bathCount: 0,
    pumpCount: 0,
    medicineCount: 0,
  }
  for (const r of records) {
    switch (r.type) {
      case 'feed':
        stats.feedCount++
        break
      case 'bottle':
        stats.bottleCount++
        stats.bottleAmount += r.amount || 0
        break
      case 'diaper':
        stats.diaperCount++
        break
      case 'sleep':
        stats.sleepCount++
        if (r.endTime) {
          stats.sleepDuration += (new Date(r.endTime).getTime() - new Date(r.startTime).getTime()) / (1000 * 60 * 60)
        }
        break
      case 'bath':
        stats.bathCount++
        break
      case 'pump':
        stats.pumpCount++
        break
      case 'medicine':
        stats.medicineCount++
        break
    }
  }
  return stats
}

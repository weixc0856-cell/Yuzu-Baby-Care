import { StorageService } from './storage'
import { generateId } from './uuid'
import type { BabyCareRecord, CreateRecordInput, BabyInfo, DailyStats } from '@/types/babyCare'
import { getDefaultBabyInfo, computeDailyStats } from '@/types/babyCare'

const STORAGE_PREFIX = 'yzb_'
const BABY_INFO_KEY = `${STORAGE_PREFIX}baby_info`

function recordsKey(date: Date): string {
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  return `${STORAGE_PREFIX}records_${y}${m}`
}

export class BabyCareService {
  static getBabyInfo(): BabyInfo {
    const val = StorageService.get<BabyInfo>(BABY_INFO_KEY)
    return val || getDefaultBabyInfo()
  }

  static saveBabyInfo(info: BabyInfo): void {
    StorageService.set(BABY_INFO_KEY, info)
  }

  static getRecordsByMonth(year: number, month: number): BabyCareRecord[] {
    const key = `${STORAGE_PREFIX}records_${year}${String(month + 1).padStart(2, '0')}`
    return StorageService.get<BabyCareRecord[]>(key) || []
  }

  static getRecordsByDate(dateStr: string): BabyCareRecord[] {
    const d = new Date(dateStr)
    const all = this.getRecordsByMonth(d.getFullYear(), d.getMonth())
    return all
      .filter(r => r.startTime.startsWith(dateStr))
      .sort((a, b) => new Date(b.startTime).getTime() - new Date(a.startTime).getTime())
  }

  static getTodayRecords(): BabyCareRecord[] {
    const today = new Date()
    const y = today.getFullYear()
    const m = String(today.getMonth() + 1).padStart(2, '0')
    const d = String(today.getDate()).padStart(2, '0')
    return this.getRecordsByDate(`${y}-${m}-${d}`)
  }

  static getTodayStats(): DailyStats {
    return computeDailyStats(this.getTodayRecords())
  }

  static create(input: CreateRecordInput): BabyCareRecord {
    const now = new Date()
    const nowISO = now.toISOString()
    const record: BabyCareRecord = {
      id: generateId(),
      type: input.type,
      startTime: input.startTime || nowISO,
      endTime: input.endTime,
      note: input.note,
      amount: input.amount,
      diaperType: input.diaperType,
      side: input.side,
      createdAt: nowISO,
      updatedAt: nowISO,
    }
    const key = recordsKey(now)
    const records = StorageService.get<BabyCareRecord[]>(key) || []
    records.push(record)
    StorageService.set(key, records)
    return record
  }

  static getById(id: string): BabyCareRecord | null {
    for (let y = 2020; y <= 2030; y++) {
      for (let m = 0; m < 12; m++) {
        const records = this.getRecordsByMonth(y, m)
        const found = records.find(r => r.id === id)
        if (found) return found
      }
    }
    return null
  }

  static update(id: string, input: Partial<CreateRecordInput>): BabyCareRecord | null {
    for (let y = 2020; y <= 2030; y++) {
      for (let m = 0; m < 12; m++) {
        const key = `${STORAGE_PREFIX}records_${y}${String(m + 1).padStart(2, '0')}`
        const records = StorageService.get<BabyCareRecord[]>(key) || []
        const idx = records.findIndex(r => r.id === id)
        if (idx !== -1) {
          const updated: BabyCareRecord = {
            ...records[idx],
            ...input,
            id: records[idx].id,
            createdAt: records[idx].createdAt,
            updatedAt: new Date().toISOString(),
          }
          records[idx] = updated
          StorageService.set(key, records)
          return updated
        }
      }
    }
    return null
  }

  static delete(id: string): boolean {
    for (let y = 2020; y <= 2030; y++) {
      for (let m = 0; m < 12; m++) {
        const key = `${STORAGE_PREFIX}records_${y}${String(m + 1).padStart(2, '0')}`
        const records = StorageService.get<BabyCareRecord[]>(key) || []
        const idx = records.findIndex(r => r.id === id)
        if (idx !== -1) {
          records.splice(idx, 1)
          StorageService.set(key, records)
          return true
        }
      }
    }
    return false
  }

  static getRecordsByMonthRange(startYear: number, startMonth: number, endYear: number, endMonth: number): BabyCareRecord[] {
    const results: BabyCareRecord[] = []
    let y = startYear, m = startMonth
    while (y < endYear || (y === endYear && m <= endMonth)) {
      const records = this.getRecordsByMonth(y, m)
      results.push(...records)
      m++
      if (m > 11) { m = 0; y++ }
    }
    return results.sort((a, b) => new Date(b.startTime).getTime() - new Date(a.startTime).getTime())
  }

  static clearAll(): void {
    for (let y = 2020; y <= 2030; y++) {
      for (let m = 0; m < 12; m++) {
        const key = `${STORAGE_PREFIX}records_${y}${String(m + 1).padStart(2, '0')}`
        StorageService.remove(key)
      }
    }
    StorageService.remove(BABY_INFO_KEY)
  }

  static exportData(): string {
    const allRecords: BabyCareRecord[] = []
    for (let y = 2020; y <= 2030; y++) {
      for (let m = 0; m < 12; m++) {
        const records = this.getRecordsByMonth(y, m)
        allRecords.push(...records)
      }
    }
    return JSON.stringify({
      babyInfo: this.getBabyInfo(),
      records: allRecords,
      exportedAt: new Date().toISOString(),
    })
  }
}

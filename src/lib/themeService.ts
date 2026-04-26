import { StorageService } from './storage'

const THEME_KEY = 'yzb_theme'
type ThemeMode = 'light' | 'dark'

let cachedRoot: Element | null = null

function getRoot(): Element | null {
  if (cachedRoot) return cachedRoot
  try {
    // uni-app App Plus: 使用 page 元素
    // H5 模式: 使用 document.documentElement
    cachedRoot = document.querySelector('page') || document.documentElement
  } catch {
    cachedRoot = null
  }
  return cachedRoot
}

export function getTheme(): ThemeMode {
  const val = StorageService.get<string>(THEME_KEY)
  return val === 'dark' || val === 'light' ? val : 'light'
}

export function setTheme(mode: ThemeMode): void {
  StorageService.set(THEME_KEY, mode)
  applyTheme(mode)
}

export function toggleTheme(): ThemeMode {
  const current = getTheme()
  const next = current === 'light' ? 'dark' : 'light'
  setTheme(next)
  return next
}

export function loadTheme(): void {
  applyTheme(getTheme())
}

function applyTheme(mode: ThemeMode): void {
  const root = getRoot()
  if (!root) return
  if (mode === 'dark') {
    root.classList.add('dark')
    root.classList.remove('light')
  } else {
    root.classList.remove('dark')
    root.classList.add('light')
  }
}

# ──────────────────────────────────────────────
# 柚子宝宝 — 前端构建同步到 Android 原生项目
# 用法: .\sync-native.ps1
# ──────────────────────────────────────────────

$AppId = "__UNI__YUZU_BABY_DEV__"
$BuildDir = "dist\build\app"
$AssetsDir = "native\app\src\main\assets\apps\$AppId\www"

Write-Host "📦 构建前端资源..." -ForegroundColor Cyan
npm run build

Write-Host "📋 同步到 Android assets..." -ForegroundColor Cyan
if (Test-Path $AssetsDir) {
    Remove-Item -Recurse -Force $AssetsDir
}
New-Item -ItemType Directory -Force -Path $AssetsDir | Out-Null
Copy-Item -Recurse -Path "$BuildDir\*" -Destination $AssetsDir

Write-Host "`n✅ 同步完成！" -ForegroundColor Green
Write-Host "   资源已复制到: $AssetsDir"
Write-Host "   使用 Android Studio 打开 native/ 目录进行编译"

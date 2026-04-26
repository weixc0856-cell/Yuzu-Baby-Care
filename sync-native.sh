#!/bin/bash
# ──────────────────────────────────────────────
# 柚子宝宝 — 前端构建同步到 Android 原生项目
# 用法: bash sync-native.sh
# ──────────────────────────────────────────────

APP_ID="__UNI__YUZU_BABY_DEV__"
BUILD_DIR="dist/build/app"
ASSETS_DIR="native/app/src/main/assets/apps/${APP_ID}/www"

echo "📦 构建前端资源..."
npm run build

echo "📋 同步到 Android assets..."
rm -rf "${ASSETS_DIR}"
mkdir -p "${ASSETS_DIR}"
cp -r "${BUILD_DIR}/" "${ASSETS_DIR}/"

echo ""
echo "✅ 同步完成！"
echo "   资源已复制到: ${ASSETS_DIR}"
echo "   使用 Android Studio 打开 native/ 目录进行编译"

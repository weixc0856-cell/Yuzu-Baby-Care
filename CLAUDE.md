# 柚子宝宝 (Yuzu Baby Care)

宝宝照护记录 App — Kotlin + Jetpack Compose 原生 Android 实现。

## 项目结构

- `native/` — 主项目（Kotlin + Jetpack Compose），Gradle 构建
- `src/` — 旧版 uni-app (Vue.js)，已迁移至 native
- `android_keystore` — 签名密钥，已在 .gitignore 中

## 架构

MVVM + Repository + Hilt DI + Room + DataStore + Jetpack Navigation Compose

## 当前状态

- 项目已通过完整代码审核（2026-04-26），3 轮修复已完成
- 代码修复：Room migration fallback、跨日刷新 timeTick、computeAge 精度、StatsViewModel 改用 Flow、删除空 Converters、RecordType.fromName 可空返回
- 遗留问题修复：@ApplicationContext 注入替换 AndroidViewModel、saveBabyInfo + save() 添加 try-catch 错误处理、添加单元测试覆盖（DateUtils / computeDailyStats / RecordType）
- 待排查：保存记录偶发闪退，已添加 catch(e: Throwable) + popBackStack() 防护，需确认错误信息

## 构建

```bash
cd native
./gradlew assembleDebug
```

# 柚子宝宝 (Yuzu Baby Care)

宝宝照护记录 App — 快速记录宝宝的吃喝拉撒睡，数据全在本地。

## 截图

_(待添加)_

## 功能

- **快速记录** — 一键记录喂奶、奶瓶、换尿布、睡觉、洗澡、吸奶、喂药、备忘
- **时间线** — 当天所有记录按时间倒序排列，支持长按删除
- **今日统计** — 喂奶次数、奶量、尿布次数、睡眠时长一目了然
- **历史统计** — 日/周/月视图，柱状图直观展示趋势
- **睡眠计时** — 开始计时→结束自动计算时长
- **尿布类型** — 湿/便/都有，快速选择
- **设置** — 宝宝姓名 + 出生日期、深色模式、数据导出

## 技术栈

| 层 | 技术 |
|---|---|
| 语言 | Kotlin |
| UI | Jetpack Compose + Material3 |
| 架构 | MVVM + Repository Pattern |
| DI | Hilt |
| 数据库 | Room (SQLite) |
| 数据持久化 | DataStore |
| 导航 | Jetpack Navigation Compose |
| 构建 | Gradle KTS |
| 最低 SDK | Android 7.0 (API 24) |
| 目标 SDK | Android 14 (API 34) |

## 项目结构

```
Yuzu-Baby-Care/
├── native/                          # 主项目
│   └── app/
│       ├── src/main/java/com/yuzubaby/app/
│       │   ├── data/
│       │   │   ├── db/              # Room 数据库、DAO、Entity
│       │   │   ├── model/           # 数据模型、枚举
│       │   │   └── repository/      # 数据仓库
│       │   ├── di/                  # Hilt 模块
│       │   ├── ui/
│       │   │   ├── component/       # 可复用 Compose 组件
│       │   │   ├── screen/
│       │   │   │   ├── home/        # 首页 (时间线 + 快捷记录)
│       │   │   │   ├── record/      # 记录详情页
│       │   │   │   ├── stats/       # 历史统计页
│       │   │   │   └── settings/    # 设置页
│       │   │   └── theme/           # 主题
│       │   └── util/                # 工具类
│       └── src/test/                # 单元测试
├── src/                             # 旧版 uni-app (已迁移)
└── README.md
```

## 构建

```bash
cd native
./gradlew assembleDebug
```

生成的 APK 在 `native/app/build/outputs/apk/debug/`。

## 架构概览

```
UI (Compose) → ViewModel → Repository → Room DB
                      ↕
               DataStore (设置)
```

- ViewModel 通过 Kotlin Flow 将数据推送到 UI
- Repository 封装 DAO 操作，ViewModel 不直接依赖数据库
- 首页使用 `timeTick + distinctUntilChanged` 实现跨日自动刷新，无需定时查询数据库
- Hilt 管理所有依赖注入

## License

MIT

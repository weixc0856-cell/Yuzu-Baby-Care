# uni-app 离线 SDK AAR 文件

## 下载地址

从 DCloud 官方下载 uni-app 离线 SDK（Android）：

https://nativesupport.dcloud.net.cn/AppDocs/Downloads/android

选择与编译器版本 **5.08** 对应的 SDK 包。

## 需要放入的 AAR 文件

将下载的 SDK 中的 `libs/` 目录下的所有 `.aar` 文件复制到这里：

```
native/app/libs/
├── uni-js-core-vue3-release.aar
├── uni-js-core-vue-release.aar
├── uniapp-vue-release.aar
└── ...（其他依赖 AAR）
```

## 版本对应

| 项目 | 版本 |
|------|------|
| 编译器版本（package.json） | 3.0.0-alpha-5000820260420001 |
| 对应 SDK 版本 | 5.08 |
| compileSdk | 34 |
| minSdk | 21 |
| targetSdk | 34 |

# TurfLogic — 杂草识别器、N-P-K 肥料配比拨盘与草坪年历

**TurfLogic** (`com.northfield.turflogic`) 是一款离线优先的 Android 农艺工作站，使用 Jetpack Compose 和 Material 3 构建，用于计算精确的 N-P-K 肥料撒播率、追踪年度氮肥预算、安排 `55°F` / `70°F` 芽前除草剂施用窗口期，以及检查冷季型和暖季型草坪的选择性除草剂安全性。

## 核心功能
- **交互式 N-P-K袋装配比与撒播机校准拨盘**：自定义 Compose `Canvas` 旋转拨盘，可计算精确的产品重量（`lbs / 1,000 sq ft` 和 `kg / 100 m²`）、袋数、撒播机设置（Scotts、Echo、Lesco、EarthWay）以及实时年度氮肥预算上限。
- **55°F / 70°F 土壤温度年历与 12 个月日历**：针对品种定制的修剪高度带、春季马唐芽前预警（`55°F`）、秋季早熟禾触发器（`70°F`）、`85°F+` 除草剂挥发锁定以及经过滤的 CSV 导出。
- **植物学草坪图鉴与杂草除草剂安全矩阵**：按叶舌、叶耳、叶芽卷旋方式和生长习性筛选百慕大草、结缕草、圣奥古斯丁草、高羊茅、肯塔基早熟禾和多年生黑麦草，并附带选择性除草剂安全徽章。
- **原生 Android 超能力**：Jetpack Glance 桌面小组件（季节性草坪窗口）与“Quick NPK Calc”应用快捷方式。
- **TurfLogic Pro (Google Play Billing v8)**：通过免权限 Android 照片选择器使用 Gemini 2.5 Flash 多模态杂草与草坪照片识别、无限多区域追踪、带品牌的 HOA PDF 营养报告，以及可选的 Google 登录和 Cloud Firestore 同步。

## 隐私与架构
- **零广告 · 零强制注册 · 零敏感权限**
- 所有核心计算器、植物学图鉴、除草剂安全规则和施用日志均 100% 离线运行。

## 从源码构建
```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

由 **Northfield Software LTD** 开发（`maanindersinghsidhu@gmail.com`）。

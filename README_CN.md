# Tactical Wheel — Minecraft Fabric 模组

一款适用于 Minecraft Fabric 的战术轮盘模组，用现代化 HUD 系统替代传统快捷栏。

## 功能

### 🎯 轮盘菜单
- **9 格轮盘**快速选择物品
- 主手和副手分别有**独立轮盘**
- 悬停显示物品图标和名称
- 鼠标驱动的流畅选择体验

### 🍖 食物轮盘
- 快速访问背包中**所有食物**
- 一键选择并**自动食用**
- 食物换到副手 → 自动吃 → 原物品自动恢复

### 🖥️ 自定义 HUD
- **血量条**：动态上限（包含吸收之心，如金苹果效果）
- **饱食度条**：带饱和度叠加显示
- **护甲条**：无护甲时自动隐藏
- **经验条**：带等级数字显示
- **指南针条**：顶部居中，显示东南西北方向
- **主副手物品**：右下角显示当前手持物品及耐久度
- 像素风格图标设计

## 按键绑定

| 按键 | 功能 | 说明 |
|:----:|:----:|:----:|
| `Left Alt` | 副手轮盘 | 按住打开轮盘，松开将选中物品切换到副手 |
| `X` | 主手轮盘 | 按住打开轮盘，松开切换到选中的快捷栏格 |
| `V` | 食物轮盘 | 按住打开轮盘，松开自动食用选中的食物 |
| `Z + L` | 切换快捷栏 | 切换原版快捷栏的显示/隐藏 |

> 所有按键都可以在 Minecraft 的"选项 → 控制"中修改。

## 安装方法

1. 安装 [Fabric Loader](https://fabricmc.net/)（0.18.2+）
2. 安装 [Fabric API](https://modrinth.com/mod/fabric-api)
3. 安装 [Fabric Language Kotlin](https://modrinth.com/mod/fabric-language-kotlin)
4. 将模组 `.jar` 文件放入 `mods/` 文件夹
5. 启动 Minecraft 1.21.11

## 项目结构

```
shared/                    ← 共享逻辑（版本无关）
  Constants.kt             ← 颜色、尺寸常量
  WheelMath.kt             ← 角度计算工具
versions/
  fabric-1.21.11/          ← 独立可编译项目
new_version.py             ← 一键创建新版本脚本
```

## 许可证

**保留所有权利 (All Rights Reserved)**

Copyright © 2025 Zzai. 保留所有权利。
未经授权禁止复制、修改或分发本模组。

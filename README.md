# Extended Blocks Mod

[![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1-green.svg)](https://minecraft.net/)
[![Forge](https://img.shields.io/badge/Forge-47.2.20-orange.svg)](https://files.minecraftforge.net/)
[![Java](https://img.shields.io/badge/Java-17%2B-blue.svg)](https://www.oracle.com/java/)

## 📖 简介

Extended Blocks 是一个功能强大的建筑类模组。该模组可以为任意方块自动生成 9 种扩展变体，包括半砖、楼梯、墙壁、栅栏等，并提供完整的自动化资源包和数据包生成系统。

## ✨ 核心功能

### 🧱 方块扩展系统
支持为任意方块自动生成以下 9 种变体：
- **半砖 (Slabs)** - 常见的建筑方块变体
- **楼梯 (Stairs)** - 带有内角和外角变体
- **墙壁 (Walls)** - 可连接的装饰性墙壁
- **栅栏 (Fences)** - 连接式栅栏
- **栅栏门 (Fence Gates)** - 可开关的栅栏门
- **压力板 (Pressure Plates)** - 重力感应板
- **栏杆 (Iron Bars)** - 连接式栏杆，支持角落连接
- **按钮 (Buttons)** - 临时激活按钮
- **活板门 (Trapdoors)** - 可开关的活板门

### 🎨 自动资源生成
- **动态资源包生成**: 自动生成到 `resourcepacks/ExtendedBlocks_Generated/`
- **智能材质继承**: 自动使用源方块的材质
- **Blockstate 自动生成**: 支持所有方块状态和旋转
- **模型自动生成**: 完整的方块和物品模型
- **自动启用**: 可配置的资源包自动启用功能

### 📦 数据包管理
- **自动复制到世界**: 将数据包自动复制到所有存档
- **新世界自动适配**: 创建新世界时自动复制数据包
- **版本跟踪**: 配置变更时自动更新数据包
- **服务端支持**: 同时支持客户端和专用服务器

### 🎮 游戏集成
- **合成配方自动生成**: 符合原版标准的配方系统
- **创造模式支持**: 自定义标签页 + 建筑方块标签页
- **多语言支持**: 自动中英文本地化
- **掉落物表**: 自动生成掉落物表
- **渲染层设置**: 正确的透明度处理

### ⚙️ 配置系统
完整的 TOML 配置系统，支持：
- 方块扩展开关控制
- 资源包自动生成开关
- 数据包自动复制控制
- 详细的方块类型配置

### 🔧 开发者工具
- **命令系统**: 完整的管理和调试命令
- **配置界面**: 图形化配置管理
- **热重载**: 配置变更检测和自动重载
- **版本管理**: 智能的配置哈希验证

## 🎯 默认生成的方块

### 🏗️ 基础建筑方块
- 石头、圆石、泥土
- 沙子、沙砾、地狱岩
- 末地石、黑曜石、玻璃

### 🧊 冰系列
- 冰、浮冰、蓝冰

### 🏺 完整陶瓦系列 (17种)
- 原版陶瓦 + 16种染色陶瓦
- 白色、橙色、品红色、淡蓝色、黄色、黄绿色
- 粉红色、灰色、淡灰色、青色、紫色、蓝色
- 棕色、绿色、红色、黑色陶瓦

## 📋 使用方法

### 🚀 基本使用

1. **安装模组**: 将 jar 文件放入 `mods` 文件夹
2. **启动游戏**: 模组会自动生成资源包和数据包
3. **查看物品**: 在创造模式的 "Extended Blocks" 标签页中查看所有扩展方块
4. **合成使用**: 使用标准的 MC 合成配方制作扩展方块

### ⚙️ 配置选项

Extended Blocks 采用双重配置系统：

#### 主配置文件
位置: `config/extendedblocks-common.toml`

```toml
# 是否自动生成资源包和数据包
autoGenerateResourcePack = true

# 是否自动启用生成的资源包
autoEnableResourcePack = true

# 是否自动复制数据包到所有存档
autoCopyDatapackToWorlds = true
```

#### 独立方块配置系统 (BlockConfigManager)
位置: `config/extendedblocks/` 文件夹

每种方块类型都有独立的配置文件：
- `slabs.txt` - 半砖配置
- `stairs.txt` - 楼梯配置  
- `walls.txt` - 墙壁配置
- `fences.txt` - 栅栏配置
- `fence_gates.txt` - 栅栏门配置
- `pressure_plates.txt` - 压力板配置
- `iron_bars.txt` - 栏杆配置
- `buttons.txt` - 按钮配置
- `trapdoors.txt` - 活板门配置

#### 配置文件格式
```txt
# ExtendedBlocks - 半砖配置文件
# 每行一个方块ID，格式: namespace:block_name
# 例如: minecraft:stone 或 modname:custom_block
# 以 # 开头的行是注释

# 支持通配符:
# * 匹配任意字符序列
# ? 匹配单个字符
# 例如: minecraft:*_terracotta 匹配所有陶瓦方块

minecraft:stone
minecraft:cobblestone
minecraft:glass

# 使用通配符匹配所有陶瓦方块
minecraft:*_terracotta

# 匹配所有木板方块
minecraft:*_planks
```

#### 通配符功能
- `*` - 匹配任意字符序列
- `?` - 匹配单个字符
- `minecraft:*_terracotta` - 匹配所有陶瓦方块
- `*:stone` - 匹配所有模组的石头方块
- `minecraft:?ed_*` - 匹配特定模式的方块

### 🎮 游戏内命令

```bash
# 显示手持物品信息
/extendedblocks show hand

# 显示快捷栏物品信息
/extendedblocks show hotbar

# 打开配置界面
/extendedblocks show configui

# 重新生成资源包和数据包 (需要OP权限)
/extendedblocks regenerate

# 重新加载资源包
/extendedblocks reload
```

## 🔧 高级配置

### 📁 文件结构
```
└── ExtendedBlocks/
    ├── config/
    │   ├── extendedblocks-common.toml          # 主配置文件
    │   └── extendedblocks/                     # 方块配置文件夹
    │       ├── slabs.txt                       # 半砖配置
    │       ├── stairs.txt                      # 楼梯配置
    │       ├── walls.txt                       # 墙壁配置
    │       ├── fences.txt                      # 栅栏配置
    │       ├── fence_gates.txt                 # 栅栏门配置
    │       ├── pressure_plates.txt             # 压力板配置
    │       ├── iron_bars.txt                   # 栏杆配置
    │       ├── buttons.txt                     # 按钮配置
    │       └── trapdoors.txt                   # 活板门配置
    ├── resourcepacks/
    │   └── ExtendedBlocks_Generated/           # 自动生成的资源包
    └── saves/
        └── [世界名]/
            └── datapacks/
                └── ExtendedBlocks_Generated/   # 自动复制的数据包
```

### 🎨 自定义方块支持

要为其他模组的方块添加支持，有两种方式：

#### 方式一：直接编辑配置文件
编辑对应的方块类型配置文件，例如 `config/extendedblocks/slabs.txt`：

```txt
# 添加其他模组的方块
minecraft:stone
yourmod:custom_block      # 其他模组的方块
anothermod:special_block  # 支持任意数量的方块

# 使用通配符批量添加
yourmod:*_ore            # 添加所有矿石方块
minecraft:*_terracotta   # 添加所有陶瓦方块
```

#### 方式二：使用通配符模式
支持强大的通配符功能：

```txt
# 匹配模式示例
minecraft:*_terracotta    # 所有陶瓦方块 (17种)
minecraft:*_planks        # 所有木板方块
*:stone                   # 所有模组的石头方块
minecraft:?ed_*           # 红色相关方块 (red_*)
yourmod:*                 # 某个模组的所有方块
```

#### 配置文件类型说明
- `slabs.txt` - 适合平坦表面的方块
- `stairs.txt` - 适合建筑装饰的方块  
- `walls.txt` - 适合围墙的方块
- `fences.txt` - 适合栅栏的方块
- `fence_gates.txt` - 适合门类的方块
- `pressure_plates.txt` - 适合压力板的方块
- `iron_bars.txt` - 适合栏杆的方块
- `buttons.txt` - 适合按钮的方块
- `trapdoors.txt` - 适合活板门的方块

### 🖥️ 服务器部署

**客户端模式**: 自动管理资源包和数据包
**专用服务器**: 仅生成数据包，自动复制到世界目录
**本地服务器**: 支持两种模式，自动检测环境

## ⚠️ 重要注意事项

### 🔄 配置更新
- **TOML 配置变更**: 修改主配置文件后需要重启游戏
- **方块配置变更**: 修改 `.txt` 配置文件后需要重启游戏
- **自动检测**: 模组会自动检测配置变更并重新生成资源包和数据包
- **通配符展开**: 启动时自动展开通配符并显示匹配的方块数量
- **配置验证**: 自动验证方块 ID 格式和存在性
- **版本管理**: 使用哈希验证确保数据包同步

### 🎮 性能考虑
- **启动时间**: 大量方块可能增加启动时间
- **内存使用**: 每个扩展方块会增加少量内存使用
- **磁盘空间**: 资源包和数据包会占用磁盘空间

### 🛡️ 兼容性
- **方块类型**: 某些特殊方块（流体、实体方块）不适合扩展
- **模组兼容**: 支持大多数模组的方块
- **版本要求**: 需要 Minecraft 1.20.1 + Forge 47.2.20+

### 🔧 故障排除

**资源包未加载**:
1. 检查 `autoEnableResourcePack` 配置
2. 使用 `/extendedblocks reload` 命令
3. 手动在资源包设置中启用

**配方不工作**:
1. 确保数据包已复制到世界
2. 检查 `autoCopyDatapackToWorlds` 配置
3. 使用 `/extendedblocks regenerate` 重新生成

**配置不生效**:
1. 检查配置文件格式是否正确（主配置为 `.toml`，方块配置为 `.txt`）
2. 确认方块 ID 拼写正确（格式：`namespace:block_name`）
3. 检查通配符模式是否匹配到方块
4. 使用 `/extendedblocks regenerate` 重新生成
5. 重启游戏以应用配置更改

**方块 ID 验证失败**:
1. 确认方块 ID 格式正确（必须包含命名空间）
2. 检查方块是否真实存在于游戏中
3. 查看日志中的 "Invalid block ID format" 警告
4. 使用通配符时确认模式正确

## 🔨 开发者指南

### 🏗️ 构建项目
```bash
# 构建 JAR 文件
./gradlew build

# 运行客户端（开发环境）
./gradlew runClient

# 运行服务端（开发环境）
./gradlew runServer

# 生成开发数据
./gradlew runData
```

### 📊 架构概览
- **Config.java**: 配置管理系统
- **DynamicBlockRegistry.java**: 动态方块注册
- **DataAndResourcePackGenerator.java**: 自动资源生成
- **ItemInfoCommands.java**: 命令系统
- **BlockConfigManager.java**: 方块配置管理

### 🧪 测试建议
1. **小规模测试**: 先添加少量方块测试
2. **性能测试**: 监控内存和启动时间
3. **兼容性测试**: 测试与其他模组的兼容性
4. **功能测试**: 验证合成配方和游戏行为

## 📝 更新日志

### 最新版本功能
- ✅ 完整的 9 种方块扩展类型
- ✅ 自动资源包和数据包生成系统
- ✅ 客户端和服务端双重支持
- ✅ 新世界自动数据包复制
- ✅ 智能配置变更检测
- ✅ 完整的命令系统
- ✅ 栏杆渲染优化（修复角落连接问题）
- ✅ 可配置的自动生成开关

## 🤝 贡献指南

### 参与贡献
1. **Fork** 本项目
2. **创建** 功能分支 (`git checkout -b feature/AmazingFeature`)
3. **提交** 更改 (`git commit -m 'Add some AmazingFeature'`)
4. **推送** 到分支 (`git push origin feature/AmazingFeature`)
5. **创建** Pull Request

### 代码规范
- 使用 Java 17+ 语法
- 遵循现有代码风格
- 添加适当的注释和文档
- 确保新功能有相应的测试

### 报告问题
如遇到问题，请提供：
- Minecraft 版本和 Forge 版本
- 模组版本和配置文件
- 详细的错误描述和重现步骤
- 相关的日志文件

## 📄 许可证

本项目采用 [MIT 许可证](LICENSE) - 查看 LICENSE 文件了解详情

## 🙏 致谢

- **Minecraft Forge** 团队提供的模组开发框架
- **Minecraft** 社区的支持和反馈
- 所有贡献者和测试者的帮助

---

**⭐ 如果这个项目对你有帮助，请给我们一个 Star！**

**🐛 发现问题？[提交 Issue](../../issues)**

**💡 有想法？[参与讨论](../../discussions)**

---

**⭐ 如果这个项目对你有帮助，请给我们一个 Star！**

**🐛 发现问题？[提交 Issue](../../issues)**

**💡 有想法？[参与讨论](../../discussions)**

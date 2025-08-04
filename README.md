# Extended Blocks Mod

## 简介
Extended Blocks 是一个 Minecraft Forge 模组，为现有的方块添加半砖（Slab）和楼梯（Stairs）版本。该模组预先注册了常用方块的扩展版本。

## 功能
- **预注册系统**: 预先注册了常用方块的半砖和楼梯版本
- **自动资源生成**: 自动利用源方块的材质生成半砖和楼梯的模型
- **完整的合成配方**: 自动生成符合MC标准的合成配方
- **创造模式支持**: 自动添加到建筑方块标签页和自定义标签页
- **多语言支持**: 自动生成中文本地化名称
- **数据生成**: 自动生成blockstate、模型、配方和掉落物表

## 支持的方块
模组预先支持以下方块的半砖和楼梯版本：

### 基础方块
- 石头 (Stone)
- 泥土 (Dirt) 
- 圆石 (Cobblestone)
- 玻璃 (Glass)
- 沙子 (Sand)
- 沙砾 (Gravel)
- 地狱岩 (Netherrack)
- 末地石 (End Stone)
- 黑曜石 (Obsidian)

### 冰系列
- 冰 (Ice)
- 浮冰 (Packed Ice)
- 蓝冰 (Blue Ice)

### 陶瓦系列
- 陶瓦 (Terracotta)
- 白色陶瓦 (White Terracotta)
- 橙色陶瓦 (Orange Terracotta)
- 品红色陶瓦 (Magenta Terracotta)
- 淡蓝色陶瓦 (Light Blue Terracotta)
- 黄色陶瓦 (Yellow Terracotta)
- 黄绿色陶瓦 (Lime Terracotta)
- 粉红色陶瓦 (Pink Terracotta)
- 灰色陶瓦 (Gray Terracotta)
- 淡灰色陶瓦 (Light Gray Terracotta)
- 青色陶瓦 (Cyan Terracotta)
- 紫色陶瓦 (Purple Terracotta)
- 蓝色陶瓦 (Blue Terracotta)
- 棕色陶瓦 (Brown Terracotta)
- 绿色陶瓦 (Green Terracotta)
- 红色陶瓦 (Red Terracotta)
- 黑色陶瓦 (Black Terracotta)

## 自动化特性

1. **自动模型生成**: 模组会自动使用源方块的材质创建半砖和楼梯的模型
2. **自动配方生成**: 
   - 半砖配方: 3个基础方块 → 6个半砖
   - 楼梯配方: 6个基础方块 → 4个楼梯
3. **自动本地化**: 根据方块名称自动生成中文显示名称
4. **自动掉落物**: 破坏时掉落自身

## 添加新方块支持

如果您想要为其他方块添加半砖和楼梯支持，需要修改源代码中的 `DynamicBlockRegistry.java` 文件：

```java
public static void registerBlocks() {
    // 现有的方块注册...
    
    // 添加新的方块
    registerBlockExtensions("your_block_name", () -> Blocks.YOUR_BLOCK);
}
```

然后重新编译模组。

## 开发者指南

### 运行时资源包生成
模组会在启动时自动生成资源包到 `resourcepacks/ExtendedBlocks_Generated/` 文件夹中，包含：
- 方块状态文件 (assets/extendedblocks/blockstates)
- 方块和物品模型 (assets/extendedblocks/models)
- 语言文件 (assets/extendedblocks/lang)
- 资源包元数据 (pack.mcmeta)

生成的资源包可以直接在游戏中作为资源包使用，提供完整的视觉效果支持。

### 开发者数据生成
如果你需要重新生成开发用的资源文件到 `src/generated/resources/`，可以运行数据生成任务：
```
./gradlew runData
```

这将生成：
- 合成配方 (data/extendedblocks/recipes)
- 掉落物表 (data/extendedblocks/loot_tables)
- 开发用的方块状态和模型文件

### 配置选项

模组提供了多个可配置选项，位于 `config/extendedblocks-common.toml` 文件中：

#### 基础配置
- `logDirtBlock`: 是否在通用设置时记录泥土方块 (默认: true)
- `magicNumber`: 一个魔法数字 (默认: 42)
- `magicNumberIntroduction`: 魔法数字的介绍信息
- `items`: 要在通用设置时记录的物品列表

#### 方块扩展配置
- `blocksToExtend`: 要创建半砖和楼梯的方块列表
  - 格式: `["namespace:block_name"]`
  - 支持原版和其他模组的方块

#### 资源包配置
- `autoEnableResourcePack`: 是否在游戏启动时自动启用生成的资源包 (默认: true)
  - 设置为 `false` 可禁用自动启用功能
  - 用户可以手动在资源包设置中启用/禁用

### 扩展系统架构

1. **Config.java**: 管理配置文件，包含要扩展的方块列表
2. **DynamicBlockRegistry.java**: 动态注册管理器，根据配置注册方块
3. **datagen/**: 数据生成器包，自动生成所有必要的资源文件
4. **Extendedblocks.java**: 主模组类，处理初始化和事件

### 添加自定义方块支持
要支持来自其他模组的方块，只需在配置文件中添加完整的方块ID：
```toml
blocksToExtend = [
    "minecraft:stone",
    "your_mod:your_block"
]
```

模组会自动：
1. 检测方块是否存在
2. 复制方块属性
3. 生成对应的材质引用
4. 创建合成配方
5. 添加本地化名称

## 编译和运行
1. 确保安装了 Java 17 或更高版本
2. 使用 Gradle 构建项目：
   ```
   ./gradlew build
   ```
3. 在开发环境中运行：
   ```
   ./gradlew runClient
   ```
4. 生成数据文件：
   ```
   ./gradlew runData
   ```

## 注意事项
- 配置更改需要重启游戏才能生效
- 某些特殊方块（如流体、实体等）可能不适合制作半砖和楼梯
- 建议在添加大量方块前先测试几个以确保兼容性

## 许可证
本项目使用 MIT 许可证。

## 贡献
欢迎提交 Issue 和 Pull Request 来改进这个模组！

### 贡献指南
1. Fork 本项目
2. 创建功能分支
3. 提交更改
4. 发起 Pull Request

请确保：
- 代码风格一致
- 添加适当的注释
- 测试新功能
- 更新文档

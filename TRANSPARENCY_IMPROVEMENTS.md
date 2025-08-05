# 扩展方块透明度和属性继承改进

## 问题描述
之前的实现中，生成的扩展方块（半砖、楼梯、墙、栅栏、栅栏门）没有正确继承源方块的透明度和其他重要属性，导致透明或半透明方块的扩展版本显示不正确。

## 解决方案

### 1. 增强的属性复制方法
创建了 `copyBlockPropertiesEnhanced()` 方法，确保以下属性被正确继承：

#### 透明度相关属性：
- **遮挡检查**: 检查源方块的 `canOcclude()` 属性，如果源方块不遮挡光线，设置扩展方块为 `noOcclusion()`
- **光传播**: 检查源方块的 `propagatesSkylightDown()` 属性，确保天空光正确传播
- **光照等级**: 复制源方块的光照发射等级 `getLightEmission()`
- **碰撞形状**: 检查源方块是否有特殊的碰撞形状（如某些装饰方块无碰撞体积）

#### 安全性处理：
- 使用 try-catch 块处理在没有世界上下文时可能出现的异常
- 提供详细的调试日志记录

### 2. 更新所有方块注册方法
所有方块类型的注册方法都已更新使用增强的属性复制：

- `registerSlabExtension()` - 半砖
- `registerStairExtension()` - 楼梯  
- `registerWallExtension()` - 墙
- `registerFenceExtension()` - 栅栏
- `registerFenceGateExtension()` - 栅栏门

### 3. 新增功能

#### 手动重新生成命令
添加了 `/extendedblocks regenerate` 命令，允许管理员手动重新生成资源包和数据包：
- 需要操作员权限（权限等级 2）
- 在后台线程执行，避免阻塞主线程
- 提供详细的反馈信息

#### 数据包和资源包统一生成
创建了新的 `DataAndResourcePackGenerator` 类：
- 同时生成资源包和数据包
- 生成到 `extendedblocks_generated` 临时目录
- 根据配置自动复制到目标位置
- 支持数据包自动复制到所有存档

## 配置选项

在 `extendedblocks-common.toml` 中新增配置：

```toml
# 是否自动启用生成的资源包
autoEnableResourcePack = true

# 是否自动复制数据包到所有存档
autoCopyDatapackToWorlds = true
```

## 生成的文件结构

```
extendedblocks_generated/
├── resourcepack/
│   ├── pack.mcmeta
│   └── assets/extendedblocks/
│       ├── blockstates/
│       ├── models/block/
│       ├── models/item/
│       └── lang/
└── datapack/
    ├── pack.mcmeta
    └── data/
        ├── extendedblocks/tags/
        └── minecraft/tags/
            ├── blocks/
            │   ├── slabs.json
            │   ├── stairs.json
            │   ├── walls.json
            │   ├── fences.json
            │   └── fence_gates.json
            └── items/
                └── [相同的标签文件]
```

## 使用示例

### 透明方块支持
现在支持的透明/半透明方块类型：
- 玻璃类方块（glass, tinted_glass 等）
- 冰类方块（ice, packed_ice, blue_ice）
- 叶子方块（各种 leaves）
- 其他透明装饰方块

### 发光方块支持
支持发光方块的光照继承：
- 海晶灯（sea_lantern）
- 萤石（glowstone）
- 各种发光方块

### 命令使用
```bash
# 重新生成所有资源包和数据包（需要OP权限）
/extendedblocks regenerate  

# 显示手持物品的详细信息
/extendedblocks show hand   

# 打开图形化配置界面（仅客户端）
/extendedblocks show configui  

# 显示热键栏中所有物品的信息
/extendedblocks show hotbar
```

### 重新生成命令详情
`/extendedblocks regenerate` 命令特性：
- **权限要求**: 操作员权限（等级2）
- **执行方式**: 后台异步执行，不阻塞游戏
- **反馈信息**: 提供详细的生成状态和结果反馈
- **自动应用**: 根据配置自动复制到目标位置

## 技术细节

### 属性继承流程
1. 使用 `BlockBehaviour.Properties.copy()` 作为基础
2. 检查源方块的遮挡属性并应用 `noOcclusion()`
3. 检查光传播属性
4. 复制光照发射等级
5. 检查特殊碰撞形状
6. 记录调试信息

### 错误处理
- 所有属性检查都包含在 try-catch 块中
- 无法检查的属性会被忽略而不是导致崩溃
- 提供详细的日志记录用于调试

## 注意事项

1. **客户端重新启动**: 资源包更改可能需要重新启动客户端才能完全生效
2. **数据包应用**: 数据包会在下次加载世界时自动应用标签
3. **性能**: 增强的属性检查可能会略微增加方块注册时间，但对运行时性能无影响
4. **兼容性**: 与现有配置文件完全兼容，无需修改现有设置

## 测试方法

1. 添加透明方块到配置文件（如 `minecraft:glass`）
2. 重新启动游戏或使用 `/extendedblocks regenerate` 命令
3. 检查生成的扩展方块是否正确显示透明度
4. 验证光照和其他视觉效果是否与源方块一致

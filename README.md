# DiagMod

一个 NeoForge 1.21.1 服务端容错 mod 修复存档历史脏数据导致的 **invalid item 刷屏** 与 **坏掉落物实体堆积**

作者 雾雨卢本伟 许可证 MIT

> 免责 本 mod 不改写存档文件 只在读 NBT 时修正坏数据 但改服务器行为前仍旧建议先备份存档 数据损失自负

## 背景

服务器长期运行 多次异常宕机 强杀 或 watchdog 崩溃 后实体保存可能中断 导致部分物品实体 NBT 损坏

- 物品 NBT 没有 `id` 字段 或完全为空
- 实体在日志里显示为 `ItemEntity['Air']`
- 加载时刷 `Skipping Entity with id ` `Fetching packet for removed entity`
- 坏实体不参与合并 不自然消失 持续堆积拖垮主线程

本 mod 在 `ItemStack` 反序列化入口做容错 把这类坏 NBT 转成空物品或指定物品

## 功能

| 配置项 | 默认 | 说明 |
|---|---|---|
| `fixEmptyItems` | `true` | 无 id 且完全为空的物品 NBT 容错为 `ItemStack.EMPTY` |
| `carcassKeys` | `[]` | 残尸型坏物品的 NBT 字段名列表 如 `count` `tag.enchantments` 命中则同样容错 |
| `replaceItem` | `""` | 坏物品替换目标 如 `minecraft:ender_pearl` 留空则修复为空物品 |
| `logFixes` | `false` | 每次修复打印日志 |

配置文件 `config/diagmod.toml` 服务端

### 示例

把无 id 的坏物品统一替换成末影珍珠 保住农场掉落物不丢失

```toml
replaceItem = "minecraft:ender_pearl"
```

识别残尸型 有 `count` 字段但无 `id` 的坏 NBT

```toml
carcassKeys = ["count"]
```

## 兼容性

- Minecraft 1.21.1
- NeoForge 21.1+
- 服务端 `side = "BOTH"` 客户端可不装

## 原理

Mixin 注入 `ItemStack` 的 NBT 反序列化方法 在读取物品时检查

1. 若 NBT 无 `id` 且无任何有效内容 修成 `ItemStack.EMPTY` 或 `replaceItem` 指定物品
2. 若 NBT 命中 `carcassKeys` 中的字段名 同样处理

这样坏物品在**加载阶段**就被修正 不会进入世界 不会刷屏 不会堆实体

## 开发

构建 安装 目录结构 改编注意 见 [DEVELOPER.md](DEVELOPER.md)

## 许可

MIT 见 [LICENSE](LICENSE)

# DiagMod 开发说明

面向改代码和查字段的人 普通使用看 [README.md](README.md)

## 构建

需要 JDK 21 仓库自带 Gradle Wrapper 版本 8.14.3

```bash
./gradlew build
```

产物在 `build/libs/` 下 文件名 `diagmod-<版本号>.jar` 版本号取自 `gradle.properties` 的 `mod_version`

CI 在 push 和 pull_request 上跑 `./gradlew build --no-daemon --console=plain` 只编译和跑测试 不发布不传产物

## 安装

1. 把 jar 放进服务器 `mods/` 目录
2. 启动一次生成 `config/diagmod.toml`
3. 按需调整配置后重启

## 目录结构

```text
build.gradle                             构建脚本 元数据占位符在这里展开
gradle.properties                        版本 依赖 作者 显示名 的单点定义
src/main/java/diagmod/DiagMod.java       配置定义与读取
src/main/java/diag/ItemStackMixin.java   反序列化入口的拦截逻辑
src/main/resources/META-INF/neoforge.mods.toml  模组元数据 全占位符
src/main/resources/diagmod.mixins.json          mixin 配置
```

## 改动注意

- 版本号 作者 显示名 许可 只改 `gradle.properties` 元数据由占位符展开 不要手改 jar 里的值
- mixin 目标是 `ItemStack.parse(HolderLookup$Provider, Tag)` 换 NeoForge 或 Minecraft 版本后必须核对签名 签名对不上时 mod 加载直接报错
- 配置是 SERVER 类型 世界加载前读不到值 拦截逻辑此时走原版 新增配置读取也要保持这个行为

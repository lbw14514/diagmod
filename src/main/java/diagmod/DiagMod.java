package diagmod;

import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

@Mod("diagmod")
public class DiagMod {
    private static final Logger LOGGER = LoggerFactory.getLogger("DiagMod");

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    private static final ModConfigSpec.BooleanValue FIX_EMPTY_ITEMS = BUILDER
            .comment("将无 id 且完全为空的物品 NBT 容错为 ItemStack.EMPTY（修复存档历史脏数据导致的 invalid item 刷屏）")
            .define("fixEmptyItems", true);
    private static final ModConfigSpec.ConfigValue<List<? extends String>> CARCASS_KEYS = BUILDER
            .comment(
                    "残尸型坏物品的 NBT 字段名（key）：物品 NBT 没有 id 但包含这些字段时，同样容错为空物品。",
                    "key 即 NBT 里的字段名，例如 NBT 为 {count:1, tag:{...}} 时填 \"count\"；",
                    "嵌套字段用点号连接，例如填 \"tag.enchantments\" 匹配 {tag:{enchantments:[...]}}。",
                    "留空（默认）只修复完全为空的 NBT；",
                    "示例：carcassKeys = [\"count\"]",
                    "示例：carcassKeys = [\"count\", \"tag.enchantments\"]")
            .defineList("carcassKeys", List.of(), o -> o instanceof String);
    private static final ModConfigSpec.BooleanValue LOG_FIXES = BUILDER
            .comment("每次容错修复时打印日志")
            .define("logFixes", false);
    private static final ModConfigSpec.ConfigValue<String> REPLACE_ITEM = BUILDER
            .comment(
                    "损坏物品的修复目标：将无 id 的坏物品 NBT 替换为该物品（格式 minecraft:ender_pearl）。",
                    "留空（默认）修复为 ItemStack.EMPTY（空气）；",
                    "填物品 id 后，空壳/残尸坏物品会被替换成该物品，避免实体消失或变空气。")
            .define("replaceItem", "");
    public static final ModConfigSpec SPEC = BUILDER.build();

    public DiagMod() {
        ModLoadingContext.get().getActiveContainer().registerConfig(ModConfig.Type.SERVER, SPEC, "diagmod.toml");
    }

    private static boolean safeBool(ModConfigSpec.BooleanValue v, boolean def) {
        try {
            return v.get();
        } catch (Exception e) {
            return def;
        }
    }

    public static boolean fixEmptyItems() {
        return safeBool(FIX_EMPTY_ITEMS, true);
    }

    public static List<String> carcassKeys() {
        try {
            List<? extends String> v = CARCASS_KEYS.get();
            return new ArrayList<>(v);
        } catch (Exception e) {
            return List.of();
        }
    }

    public static boolean logFixes() {
        return safeBool(LOG_FIXES, false);
    }

    public static String replaceItem() {
        try {
            return REPLACE_ITEM.get();
        } catch (Exception e) {
            return "";
        }
    }

    public static void log(String msg) {
        if (safeBool(LOG_FIXES, false)) {
            LOGGER.info(msg);
        }
    }
}

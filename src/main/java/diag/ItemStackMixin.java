package diag;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import diagmod.DiagMod;

import java.util.List;
import java.util.Optional;

@Mixin(ItemStack.class)
public class ItemStackMixin {
    @Inject(method = "parse(Lnet/minecraft/core/HolderLookup$Provider;Lnet/minecraft/nbt/Tag;)Ljava/util/Optional;", at = @At("HEAD"), cancellable = true)
    private static void fixEmptyParse(HolderLookup.Provider provider, Tag tag, CallbackInfoReturnable<Optional<ItemStack>> cir) {
        if (!(tag instanceof CompoundTag ct) || ct.contains("id")) {
            return;
        }
        boolean empty = ct.isEmpty();
        boolean carcass = !empty && matchesCarcass(ct);
        if (empty && DiagMod.fixEmptyItems()) {
            DiagMod.log("[DiagMod] 修复空壳物品 NBT: " + ct);
            cir.setReturnValue(Optional.of(replacedStack(ct)));
            return;
        }
        if (carcass) {
            DiagMod.log("[DiagMod] 修复残尸物品 NBT: " + ct);
            cir.setReturnValue(Optional.of(replacedStack(ct)));
        }
    }

    private static ItemStack replacedStack(CompoundTag ct) {
        String id = DiagMod.replaceItem();
        if (id == null || id.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ResourceLocation rl = ResourceLocation.tryParse(id);
        Item item = rl == null ? null : BuiltInRegistries.ITEM.get(rl);
        if (item == null || item == Items.AIR) {
            return ItemStack.EMPTY;
        }
        int count = 1;
        Tag c = ct.get("count");
        if (c instanceof net.minecraft.nbt.IntTag it) {
            count = it.getAsInt();
            if (count < 1) {
                count = 1;
            }
            if (count > 99) {
                count = 1;
            }
        }
        return new ItemStack(item, count);
    }

    private static boolean matchesCarcass(CompoundTag ct) {
        List<String> keys = DiagMod.carcassKeys();
        for (String key : keys) {
            if (containsPath(ct, key.split("\\."))) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsPath(CompoundTag root, String[] parts) {
        CompoundTag cur = root;
        for (int i = 0; i < parts.length; i++) {
            String p = parts[i];
            if (p.isEmpty() || !cur.contains(p)) {
                return false;
            }
            if (i == parts.length - 1) {
                return true;
            }
            Tag t = cur.get(p);
            if (!(t instanceof CompoundTag nt)) {
                return false;
            }
            cur = nt;
        }
        return false;
    }
}

package com.ruinscraft.panilla.paper.v1_21_5;

import com.ruinscraft.panilla.api.IInventoryCleaner;
import com.ruinscraft.panilla.api.IPanilla;
import com.ruinscraft.panilla.api.IPanillaPlayer;
import com.ruinscraft.panilla.api.exception.FailedNbt;
import com.ruinscraft.panilla.api.exception.FailedNbtList;
import com.ruinscraft.panilla.api.nbt.INbtTagCompound;
import com.ruinscraft.panilla.api.nbt.checks.NbtChecks;
import com.ruinscraft.panilla.paper.v1_21_5.nbt.NbtTagCompound;
import de.tr7zw.changeme.nbtapi.NBTContainer;
import de.tr7zw.changeme.nbtapi.NBTReflectionUtil;
import de.tr7zw.changeme.nbtapi.iface.ReadWriteNBT;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.bukkit.craftbukkit.entity.CraftPlayer;

import java.util.function.Consumer;

public class InventoryCleaner implements IInventoryCleaner {

    private final IPanilla panilla;

    public InventoryCleaner(IPanilla panilla) {
        this.panilla = panilla;
    }

    private static void modifyComponents(ItemStack item, Consumer<ReadWriteNBT> consumer) {
        NBTContainer nbti = NBTReflectionUtil.convertNMSItemtoNBTCompound(item);
        consumer.accept(nbti.getOrCreateCompound("components"));
        ItemStack tmp = (ItemStack) NBTReflectionUtil.convertNBTCompoundtoNMSItem(nbti);
        item.restorePatch(tmp.getComponentsPatch());
    }

    @Override
    public void clean(IPanillaPlayer player) {
        CraftPlayer craftPlayer = (CraftPlayer) player.getHandle();
        Inventory container = craftPlayer.getHandle().getInventory();

        for (int slot = 0; slot < container.getContents().size(); slot++) {
            ItemStack itemStack = container.getContents().get(slot);

            if (itemStack == null || itemStack.isEmpty() || itemStack.getComponents().isEmpty()) {
                continue;
            }

            INbtTagCompound tag = new NbtTagCompound(NBTReflectionUtil.convertNMSItemtoNBTCompound(itemStack).getCompound("components"));
            String itemName = itemStack.getItem().getDescriptionId();

            FailedNbtList failedNbtList = NbtChecks.checkAll(tag, itemName, panilla);

            for (FailedNbt failedNbt : failedNbtList) {
                if (FailedNbt.failsThreshold(failedNbt)) {
                    // DataComponentMap is not mutable through its iterator: replace the stack with a clean one
                    container.setItem(slot, new ItemStack(itemStack.getItem(), itemStack.getCount()));
                    break;
                } else if (FailedNbt.fails(failedNbt)) {
                    modifyComponents(itemStack, s -> s.removeKey(failedNbt.key));
                    break;
                }
            }
        }
    }
}

package com.emc.originalboxreset.registry;

import com.emc.originalboxreset.EmcOriginalBoxResetMod;
import com.emc.originalboxreset.item.OriginalChestItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> REGISTRY = DeferredRegister.create(ForgeRegistries.ITEMS, EmcOriginalBoxResetMod.MODID);

    public static final RegistryObject<Item> ORIGINAL_CHEST = REGISTRY.register("original_chest",
            () -> new OriginalChestItem(ModBlocks.ORIGINAL_CHEST.get(), new Item.Properties()));

    private ModItems() {
    }
}

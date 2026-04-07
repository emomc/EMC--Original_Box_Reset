package com.emc.originalboxreset.registry;

import com.emc.originalboxreset.EmcOriginalBoxResetMod;
import com.emc.originalboxreset.block.OriginalChestBlock;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> REGISTRY = DeferredRegister.create(ForgeRegistries.BLOCKS, EmcOriginalBoxResetMod.MODID);

    public static final RegistryObject<Block> ORIGINAL_CHEST = REGISTRY.register("original_chest", OriginalChestBlock::new);

    private ModBlocks() {
    }
}

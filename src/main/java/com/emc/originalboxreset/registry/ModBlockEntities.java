package com.emc.originalboxreset.registry;

import com.emc.originalboxreset.EmcOriginalBoxResetMod;
import com.emc.originalboxreset.block.entity.OriginalChestBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, EmcOriginalBoxResetMod.MODID);

    public static final RegistryObject<BlockEntityType<OriginalChestBlockEntity>> ORIGINAL_CHEST_BLOCK_ENTITY =
            REGISTRY.register("original_chest",
                    () -> BlockEntityType.Builder.of(OriginalChestBlockEntity::new, ModBlocks.ORIGINAL_CHEST.get()).build(null));

    private ModBlockEntities() {
    }
}

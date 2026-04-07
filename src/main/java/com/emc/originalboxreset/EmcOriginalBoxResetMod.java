package com.emc.originalboxreset;

import com.emc.originalboxreset.client.OriginalChestRenderer;
import com.emc.originalboxreset.registry.ModBlockEntities;
import com.emc.originalboxreset.registry.ModBlocks;
import com.emc.originalboxreset.registry.ModCreativeTabs;
import com.emc.originalboxreset.registry.ModItems;
import com.mojang.logging.LogUtils;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(EmcOriginalBoxResetMod.MODID)
public class EmcOriginalBoxResetMod {
    public static final String MODID = "emc_original_box_reset";
    public static final Logger LOGGER = LogUtils.getLogger();

    public EmcOriginalBoxResetMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModBlocks.REGISTRY.register(modEventBus);
        ModItems.REGISTRY.register(modEventBus);
        ModBlockEntities.REGISTRY.register(modEventBus);
        ModCreativeTabs.REGISTRY.register(modEventBus);

        modEventBus.addListener(this::addCreative);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(ModItems.ORIGINAL_CHEST.get());
        }
    }

    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class ClientEvents {
        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerBlockEntityRenderer(ModBlockEntities.ORIGINAL_CHEST_BLOCK_ENTITY.get(), OriginalChestRenderer::new);
        }
    }
}

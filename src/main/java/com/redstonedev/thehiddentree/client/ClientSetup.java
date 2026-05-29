package com.redstonedev.thehiddentree.client;

import com.redstonedev.thehiddentree.client.renderer.KillerTreeRenderer;
import com.redstonedev.thehiddentree.init.ModEntities;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public class ClientSetup {
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            EntityRenderers.register(ModEntities.KILLER_TREE.get(), KillerTreeRenderer::new);
        });
    }
}

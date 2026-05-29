package com.redstonedev.thehiddentree;

import com.mojang.logging.LogUtils;
import com.redstonedev.thehiddentree.client.ClientSetup;
import com.redstonedev.thehiddentree.entity.KillerTreeEntity;
import com.redstonedev.thehiddentree.event.ForgeEvents;
import com.redstonedev.thehiddentree.init.ModEntities;
import com.redstonedev.thehiddentree.init.ModItems;
import com.redstonedev.thehiddentree.init.ModSounds;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import software.bernie.geckolib3.GeckoLib;

@Mod(TheHiddenTree.MODID)
public class TheHiddenTree {
    public static final String MODID = "the_hidden_tree";
    public static final Logger LOGGER = LogUtils.getLogger();

    public TheHiddenTree() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        GeckoLib.initialize();
        ModEntities.ENTITIES.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModSounds.SOUND_EVENTS.register(modBus);
        modBus.addListener(this::commonSetup);
        modBus.addListener(this::clientSetup);
        modBus.addListener(this::entityAttributes);
        MinecraftForge.EVENT_BUS.register(new ForgeEvents());
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("The Hidden Tree - something grows wrong");
    }

    private void clientSetup(final FMLClientSetupEvent event) {
        ClientSetup.onClientSetup(event);
    }

    private void entityAttributes(final EntityAttributeCreationEvent event) {
        event.put(ModEntities.KILLER_TREE.get(), KillerTreeEntity.createAttributes().build());
    }
}

package com.redstonedev.thehiddentree.init;

import com.redstonedev.thehiddentree.TheHiddenTree;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, TheHiddenTree.MODID);

    public static final RegistryObject<ForgeSpawnEggItem> KILLER_TREE_SPAWN_EGG =
            ITEMS.register("the_killer_tree_spawn_egg",
                    () -> new ForgeSpawnEggItem(
                            ModEntities.KILLER_TREE,
                            0x0D7E36,  // leaf green
                            0x4F3A3A,  // bark brown
                            new Item.Properties().tab(CreativeModeTab.TAB_MISC)));
}

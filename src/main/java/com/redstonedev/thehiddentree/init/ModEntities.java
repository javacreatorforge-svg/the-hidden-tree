package com.redstonedev.thehiddentree.init;

import com.redstonedev.thehiddentree.TheHiddenTree;
import com.redstonedev.thehiddentree.entity.KillerTreeEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, TheHiddenTree.MODID);

    public static final RegistryObject<EntityType<KillerTreeEntity>> KILLER_TREE =
            ENTITIES.register("the_killer_tree", () -> EntityType.Builder
                    .<KillerTreeEntity>of(KillerTreeEntity::new, MobCategory.MONSTER)
                    .sized(1.2F, 3.0F)
                    .clientTrackingRange(16)
                    .build(new ResourceLocation(TheHiddenTree.MODID, "the_killer_tree").toString()));
}

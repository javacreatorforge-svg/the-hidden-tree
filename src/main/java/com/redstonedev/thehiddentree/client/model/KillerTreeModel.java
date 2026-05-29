package com.redstonedev.thehiddentree.client.model;

import com.redstonedev.thehiddentree.TheHiddenTree;
import com.redstonedev.thehiddentree.entity.KillerTreeEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib3.model.AnimatedGeoModel;

public class KillerTreeModel extends AnimatedGeoModel<KillerTreeEntity> {
    private static final ResourceLocation MODEL =
            new ResourceLocation(TheHiddenTree.MODID, "geo/the_killer_tree.geo.json");
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(TheHiddenTree.MODID, "textures/entity/the_killer_tree.png");
    private static final ResourceLocation ANIMATIONS =
            new ResourceLocation(TheHiddenTree.MODID, "animations/the_killer_tree.animation.json");

    @Override public ResourceLocation getModelResource(KillerTreeEntity e)     { return MODEL; }
    @Override public ResourceLocation getTextureResource(KillerTreeEntity e)   { return TEXTURE; }
    @Override public ResourceLocation getAnimationResource(KillerTreeEntity e) { return ANIMATIONS; }
}

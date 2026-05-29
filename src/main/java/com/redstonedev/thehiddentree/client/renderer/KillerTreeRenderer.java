package com.redstonedev.thehiddentree.client.renderer;

import com.redstonedev.thehiddentree.client.model.KillerTreeModel;
import com.redstonedev.thehiddentree.entity.KillerTreeEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

@OnlyIn(Dist.CLIENT)
public class KillerTreeRenderer extends GeoEntityRenderer<KillerTreeEntity> {
    public KillerTreeRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new KillerTreeModel());
        this.shadowRadius = 0.6F;
    }
}

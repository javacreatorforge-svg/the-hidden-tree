package com.redstonedev.thehiddentree.client.sound;

import com.redstonedev.thehiddentree.entity.KillerTreeEntity;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class ClientChaseSoundStarter {
    private ClientChaseSoundStarter() {}
    public static void start(KillerTreeEntity entity) {
        Minecraft.getInstance().getSoundManager().play(new KillerTreeChaseSoundInstance(entity));
    }
}
